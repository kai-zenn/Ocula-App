package com.example.ocula_app.feature.teacher.quizzes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ocula_app.core.common.AppResult
import com.example.ocula_app.domain.model.QuizStatus
import com.example.ocula_app.domain.model.QuizVersionStatus
import com.example.ocula_app.domain.model.TeacherQuizOptionInput
import com.example.ocula_app.domain.repository.TeacherQuizRepository
import com.example.ocula_app.feature.teacher.common.formatContentError
import java.math.BigDecimal
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TeacherQuizEditorViewModel(
    val topicId: String,
    val quizId: String?,
    private val quizRepository: TeacherQuizRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(TeacherQuizEditorUiState(quizId = quizId))
    val uiState: StateFlow<TeacherQuizEditorUiState> = _uiState.asStateFlow()

    private val _effects = Channel<TeacherQuizEditorEffect>(Channel.BUFFERED)
    val effects: Flow<TeacherQuizEditorEffect> = _effects.receiveAsFlow()

    init {
        if (!quizId.isNullOrBlank()) {
            loadQuizDetail(quizId, preserveActiveVersionId = false)
        }
    }

    fun loadQuizDetail(qId: String, preserveActiveVersionId: Boolean = false) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = quizRepository.getQuizDetail(qId)) {
                is AppResult.Success -> {
                    val detail = result.value
                    val quiz = detail.quiz
                    val versions = detail.versions
                    val defaultVersion = versions.firstOrNull { it.status == QuizVersionStatus.DRAFT }
                        ?: versions.maxByOrNull { it.versionNumber }

                    val targetVersionSummary = if (preserveActiveVersionId && _uiState.value.activeVersionId != null) {
                        versions.find { it.id == _uiState.value.activeVersionId } ?: defaultVersion
                    } else {
                        defaultVersion
                    }

                    _uiState.update {
                        it.copy(
                            quizId = quiz.id,
                            quiz = quiz,
                            titleInput = quiz.title,
                            descInput = quiz.description.orEmpty(),
                            versions = versions,
                            activeVersionId = targetVersionSummary?.id,
                            activeVersionNumber = targetVersionSummary?.versionNumber ?: 1,
                            activeVersionStatus = targetVersionSummary?.status ?: QuizVersionStatus.DRAFT,
                            instructionsInput = targetVersionSummary?.instructions.orEmpty(),
                            maxAttemptsInput = targetVersionSummary?.maxAttempts?.toString().orEmpty(),
                        )
                    }

                    if (targetVersionSummary != null) {
                        loadVersionDetail(targetVersionSummary.id)
                    } else {
                        _uiState.update { it.copy(isLoading = false, questions = emptyList()) }
                    }
                }
                is AppResult.Failure -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = formatContentError(result.error),
                        )
                    }
                }
            }
        }
    }

    private suspend fun loadVersionDetail(versionId: String) {
        when (val result = quizRepository.getQuizVersion(versionId)) {
            is AppResult.Success -> {
                val version = result.value
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        activeVersionId = version.id,
                        activeVersionNumber = version.versionNumber,
                        activeVersionStatus = version.status,
                        instructionsInput = version.instructions.orEmpty(),
                        maxAttemptsInput = version.maxAttempts?.toString().orEmpty(),
                        questions = version.questions,
                    )
                }
            }
            is AppResult.Failure -> {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        questions = emptyList(),
                        errorMessage = formatContentError(result.error),
                    )
                }
            }
        }
    }

    fun onTitleChanged(value: String) {
        val trimmed = value.trim()
        val err = when {
            trimmed.isBlank() -> "Judul kuis tidak boleh kosong"
            trimmed.length > 160 -> "Judul kuis maksimal 160 karakter"
            else -> null
        }
        _uiState.update {
            it.copy(
                titleInput = value,
                titleError = err,
                errorMessage = null,
            )
        }
    }

    fun onDescChanged(value: String) {
        _uiState.update { it.copy(descInput = value, errorMessage = null) }
    }

    fun onInstructionsChanged(value: String) {
        _uiState.update { it.copy(instructionsInput = value, errorMessage = null) }
    }

    fun onMaxAttemptsChanged(value: String) {
        val digits = value.filter { it.isDigit() }
        val finalValue = if (digits == "0") "" else digits
        _uiState.update { it.copy(maxAttemptsInput = finalValue, errorMessage = null) }
    }

    fun saveQuizMetadata() {
        val currentState = _uiState.value
        if (currentState.isSavingQuiz) return

        val title = currentState.titleInput.trim()
        if (title.isBlank() || title.length > 160) {
            _uiState.update { it.copy(titleError = "Judul kuis wajib diisi (maks. 160 karakter)") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSavingQuiz = true, errorMessage = null) }
            val currentQuizId = currentState.quizId
            val result = if (currentQuizId.isNullOrBlank()) {
                quizRepository.createQuiz(
                    topicId = topicId,
                    title = title,
                    description = currentState.descInput.ifBlank { null },
                )
            } else {
                quizRepository.updateQuiz(
                    quizId = currentQuizId,
                    title = title,
                    description = currentState.descInput.trim(),
                )
            }
            _uiState.update { it.copy(isSavingQuiz = false) }

            when (result) {
                is AppResult.Success -> {
                    val quiz = result.value
                    _uiState.update { it.copy(quizId = quiz.id, quiz = quiz) }
                    _effects.send(TeacherQuizEditorEffect.ShowMessage("Informasi kuis berhasil disimpan"))
                    loadQuizDetail(quiz.id, preserveActiveVersionId = true)
                }
                is AppResult.Failure -> {
                    _uiState.update { it.copy(errorMessage = formatContentError(result.error)) }
                }
            }
        }
    }

    fun updateQuizStatus(status: QuizStatus) {
        val currentState = _uiState.value
        val currentQuizId = currentState.quizId ?: return
        if (currentState.isSavingQuiz) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSavingQuiz = true, errorMessage = null) }
            val result = quizRepository.updateQuiz(quizId = currentQuizId, status = status)
            _uiState.update { it.copy(isSavingQuiz = false) }

            when (result) {
                is AppResult.Success -> {
                    _effects.send(TeacherQuizEditorEffect.ShowMessage("Status kuis berhasil diubah"))
                    loadQuizDetail(currentQuizId, preserveActiveVersionId = true)
                }
                is AppResult.Failure -> {
                    _uiState.update { it.copy(errorMessage = formatContentError(result.error)) }
                }
            }
        }
    }

    fun createVersion() {
        val currentState = _uiState.value
        val currentQuizId = currentState.quizId ?: return
        if (currentState.isCreatingVersion) return

        if (currentState.versions.any { it.status == QuizVersionStatus.DRAFT }) {
            _uiState.update { it.copy(errorMessage = "Sudah ada versi DRAFT. Selesaikan atau publikasikan versi DRAFT yang ada terlebih dahulu.") }
            return
        }
        if (currentState.quiz?.status == QuizStatus.ARCHIVED) {
            _uiState.update { it.copy(errorMessage = "Kuis berstatus ARCHIVED tidak dapat ditambahkan versi baru.") }
            return
        }

        val attemptsStr = currentState.maxAttemptsInput.trim()
        val attempts = if (attemptsStr.isBlank()) {
            null
        } else {
            val parsed = attemptsStr.toIntOrNull()
            if (parsed == null || parsed < 1) {
                _uiState.update { it.copy(errorMessage = "Batas percobaan maksimal wajib integer >= 1") }
                return
            }
            parsed
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isCreatingVersion = true, errorMessage = null) }
            val result = quizRepository.createQuizVersion(
                quizId = currentQuizId,
                instructions = currentState.instructionsInput.ifBlank { null },
                maxAttempts = attempts,
            )
            _uiState.update { it.copy(isCreatingVersion = false) }

            when (result) {
                is AppResult.Success -> {
                    _effects.send(TeacherQuizEditorEffect.ShowMessage("Versi draft baru berhasil dibuat"))
                    loadQuizDetail(currentQuizId, preserveActiveVersionId = false)
                }
                is AppResult.Failure -> {
                    _uiState.update { it.copy(errorMessage = formatContentError(result.error)) }
                }
            }
        }
    }

    fun saveVersionSettings() {
        val currentState = _uiState.value
        val versionId = currentState.activeVersionId ?: return
        if (currentState.isSavingVersion) return
        if (currentState.activeVersionStatus != QuizVersionStatus.DRAFT) {
            _uiState.update { it.copy(errorMessage = "Pengaturan hanya dapat disimpan pada versi DRAFT.") }
            return
        }

        val attemptsStr = currentState.maxAttemptsInput.trim()
        val attempts = if (attemptsStr.isBlank()) {
            null
        } else {
            val parsed = attemptsStr.toIntOrNull()
            if (parsed == null || parsed < 1) {
                _uiState.update { it.copy(errorMessage = "Batas percobaan maksimal wajib integer >= 1") }
                return
            }
            parsed
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSavingVersion = true, errorMessage = null) }
            val result = quizRepository.updateQuizVersion(
                versionId = versionId,
                instructions = currentState.instructionsInput.trim(),
                maxAttempts = attempts,
            )
            _uiState.update { it.copy(isSavingVersion = false) }

            when (result) {
                is AppResult.Success -> {
                    _effects.send(TeacherQuizEditorEffect.ShowMessage("Pengaturan versi berhasil disimpan"))
                    loadVersionDetail(versionId)
                }
                is AppResult.Failure -> {
                    _uiState.update { it.copy(errorMessage = formatContentError(result.error)) }
                }
            }
        }
    }

    fun selectVersion(versionId: String) {
        viewModelScope.launch {
            val previousState = _uiState.value
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = quizRepository.getQuizVersion(versionId)) {
                is AppResult.Success -> {
                    val version = result.value
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            activeVersionId = version.id,
                            activeVersionNumber = version.versionNumber,
                            activeVersionStatus = version.status,
                            instructionsInput = version.instructions.orEmpty(),
                            maxAttemptsInput = version.maxAttempts?.toString().orEmpty(),
                            questions = version.questions,
                        )
                    }
                }
                is AppResult.Failure -> {
                    _uiState.update {
                        previousState.copy(
                            isLoading = false,
                            errorMessage = formatContentError(result.error),
                        )
                    }
                }
            }
        }
    }

    fun onQuestionTextChanged(value: String) {
        _uiState.update {
            it.copy(
                questionTextInput = value,
                questionTextError = null,
                errorMessage = null,
            )
        }
    }

    fun onOptionTextChanged(index: Int, text: String) {
        _uiState.update { state ->
            val updatedOptions = state.optionInputs.toMutableList()
            if (index in updatedOptions.indices) {
                updatedOptions[index] = text
            }
            state.copy(optionInputs = updatedOptions, errorMessage = null)
        }
    }

    fun onCorrectOptionSelected(index: Int) {
        _uiState.update { it.copy(correctOptionIndex = index) }
    }

    fun addQuestion() {
        val currentState = _uiState.value
        val versionId = currentState.activeVersionId ?: return
        if (currentState.isSavingQuestion) return
        if (currentState.activeVersionStatus != QuizVersionStatus.DRAFT) {
            _uiState.update { it.copy(errorMessage = "Soal hanya dapat ditambahkan pada versi DRAFT.") }
            return
        }

        val prompt = currentState.questionTextInput.trim()
        if (prompt.isBlank()) {
            _uiState.update { it.copy(questionTextError = "Pertanyaan wajib diisi") }
            return
        }

        val filledOptions = currentState.optionInputs.mapIndexed { idx, text ->
            Pair(text.trim(), idx)
        }.filter { it.first.isNotBlank() }

        if (filledOptions.size < 2) {
            _uiState.update { it.copy(errorMessage = "Setiap soal harus memiliki minimal 2 pilihan jawaban yang terisi.") }
            return
        }

        val correctText = currentState.optionInputs.getOrNull(currentState.correctOptionIndex)?.trim().orEmpty()
        if (correctText.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Pilihan yang dipilih sebagai jawaban benar tidak boleh kosong.") }
            return
        }

        val optionInputs = filledOptions.mapIndexed { newIdx, (text, originalIdx) ->
            TeacherQuizOptionInput(
                contentText = text,
                isCorrect = originalIdx == currentState.correctOptionIndex,
                position = newIdx,
            )
        }

        val newPosition = (currentState.questions.maxOfOrNull { it.position } ?: -1) + 1

        viewModelScope.launch {
            _uiState.update { it.copy(isSavingQuestion = true, errorMessage = null) }
            val result = quizRepository.createQuestion(
                versionId = versionId,
                promptText = prompt,
                points = BigDecimal("1.000"),
                position = newPosition,
                options = optionInputs,
            )
            _uiState.update { it.copy(isSavingQuestion = false) }

            when (result) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(
                            questionTextInput = "",
                            optionInputs = listOf("", "", "", ""),
                            correctOptionIndex = 0,
                            questionTextError = null,
                        )
                    }
                    _effects.send(TeacherQuizEditorEffect.ShowMessage("Soal berhasil ditambahkan"))
                    loadVersionDetail(versionId)
                }
                is AppResult.Failure -> {
                    _uiState.update { it.copy(errorMessage = formatContentError(result.error)) }
                }
            }
        }
    }

    fun deleteQuestion(questionId: String) {
        val currentState = _uiState.value
        val versionId = currentState.activeVersionId ?: return
        if (currentState.isSavingQuestion) return
        if (currentState.activeVersionStatus != QuizVersionStatus.DRAFT) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSavingQuestion = true, errorMessage = null) }
            val result = quizRepository.deleteQuestion(questionId)
            _uiState.update { it.copy(isSavingQuestion = false) }

            when (result) {
                is AppResult.Success -> {
                    _effects.send(TeacherQuizEditorEffect.ShowMessage("Soal dihapus"))
                    loadVersionDetail(versionId)
                }
                is AppResult.Failure -> {
                    _uiState.update { it.copy(errorMessage = formatContentError(result.error)) }
                }
            }
        }
    }

    fun publishVersion() {
        val currentState = _uiState.value
        val versionId = currentState.activeVersionId ?: return
        if (currentState.isPublishingVersion || currentState.isSavingQuestion || currentState.isSavingVersion) return

        if (currentState.questions.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Versi kuis harus memiliki minimal 1 soal sebelum dipublikasikan.") }
            return
        }

        val invalidQuestion = currentState.questions.firstOrNull { q ->
            q.options.size < 2 || q.options.count { it.isCorrect } != 1
        }
        if (invalidQuestion != null) {
            _uiState.update { it.copy(errorMessage = "Setiap soal harus memiliki minimal 2 pilihan dan tepat 1 pilihan benar.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isPublishingVersion = true, errorMessage = null) }
            val result = quizRepository.publishQuizVersion(versionId)
            _uiState.update { it.copy(isPublishingVersion = false) }

            when (result) {
                is AppResult.Success -> {
                    _effects.send(TeacherQuizEditorEffect.ShowMessage("Versi kuis berhasil dipublikasikan"))
                    currentState.quizId?.let { loadQuizDetail(it, preserveActiveVersionId = true) }
                }
                is AppResult.Failure -> {
                    _uiState.update { it.copy(errorMessage = formatContentError(result.error)) }
                }
            }
        }
    }

    fun onBackClick() {
        viewModelScope.launch {
            _effects.send(TeacherQuizEditorEffect.NavigateBack)
        }
    }

    class Factory(
        private val topicId: String,
        private val quizId: String?,
        private val quizRepository: TeacherQuizRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TeacherQuizEditorViewModel(topicId, quizId, quizRepository) as T
        }
    }
}
