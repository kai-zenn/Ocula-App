package com.example.ocula_app.feature.teacher.quizzes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ocula_app.core.common.AppResult
import com.example.ocula_app.domain.model.QuizVersionStatus
import com.example.ocula_app.domain.model.TeacherQuizOption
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
            loadQuizDetail(quizId)
        }
    }

    fun loadQuizDetail(qId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = quizRepository.getQuizDetail(qId)) {
                is AppResult.Success -> {
                    val detail = result.value
                    val quiz = detail.quiz
                    val latestVersionSummary = detail.versions.firstOrNull()

                    _uiState.update {
                        it.copy(
                            quizId = quiz.id,
                            quiz = quiz,
                            titleInput = quiz.title,
                            descInput = quiz.description.orEmpty(),
                            versions = detail.versions,
                            activeVersionId = latestVersionSummary?.id,
                            activeVersionNumber = latestVersionSummary?.versionNumber ?: 1,
                            activeVersionStatus = latestVersionSummary?.status ?: QuizVersionStatus.DRAFT,
                            instructionsInput = latestVersionSummary?.instructions.orEmpty(),
                            maxAttemptsInput = (latestVersionSummary?.maxAttempts ?: 1).toString(),
                        )
                    }

                    if (latestVersionSummary != null) {
                        loadVersionDetail(latestVersionSummary.id)
                    } else {
                        _uiState.update { it.copy(isLoading = false) }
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
                        maxAttemptsInput = (version.maxAttempts ?: 1).toString(),
                        questions = version.questions,
                    )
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
        _uiState.update { it.copy(maxAttemptsInput = digits, errorMessage = null) }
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
                    loadQuizDetail(quiz.id)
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

        val attempts = currentState.maxAttemptsInput.toIntOrNull() ?: 1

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
                    loadQuizDetail(currentQuizId)
                }
                is AppResult.Failure -> {
                    _uiState.update { it.copy(errorMessage = formatContentError(result.error)) }
                }
            }
        }
    }

    fun selectVersion(versionId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            loadVersionDetail(versionId)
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
        if (currentState.activeVersionStatus != QuizVersionStatus.DRAFT) {
            _uiState.update { it.copy(errorMessage = "Soal hanya dapat ditambahkan pada versi DRAFT.") }
            return
        }

        val prompt = currentState.questionTextInput.trim()
        if (prompt.isBlank()) {
            _uiState.update { it.copy(questionTextError = "Pertanyaan wajib diisi") }
            return
        }

        val inlineOptions = currentState.optionInputs.mapIndexed { idx, text ->
            TeacherQuizOption(
                id = "",
                questionId = "",
                contentJson = null,
                contentText = text.trim().ifBlank { "Pilihan ${idx + 1}" },
                isCorrect = idx == currentState.correctOptionIndex,
                position = idx,
            )
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSavingQuestion = true, errorMessage = null) }
            val result = quizRepository.createQuestion(
                versionId = versionId,
                promptText = prompt,
                points = BigDecimal("1.000"),
                position = currentState.questions.size,
                options = inlineOptions,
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
        if (currentState.isPublishingVersion) return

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
                    currentState.quizId?.let { loadQuizDetail(it) }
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
