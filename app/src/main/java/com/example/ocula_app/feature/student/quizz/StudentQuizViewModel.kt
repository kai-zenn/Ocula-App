package com.example.ocula_app.feature.student.quizz

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.ocula_app.core.common.AppError
import com.example.ocula_app.core.common.AppResult
import com.example.ocula_app.domain.model.SubmittedQuizAnswer
import com.example.ocula_app.domain.repository.StudentQuizRepository
import com.example.ocula_app.feature.student.common.formatScore
import com.example.ocula_app.feature.student.common.latestSubmittedAttempt
import java.util.UUID
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class StudentQuizViewModel(
    val enrollmentId: String,
    val quizId: String,
    val publishedVersionId: String,
    private val studentQuizRepository: StudentQuizRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val generatedClientAttemptId = UUID.randomUUID().toString()
    private val quizTitleParam = savedStateHandle.get<String>("quiz_title") ?: "Kuis"

    private val _uiState = MutableStateFlow(
        StudentQuizUiState(
            enrollmentId = enrollmentId,
            quizId = quizId,
            publishedVersionId = publishedVersionId,
            clientAttemptId = generatedClientAttemptId,
            quizTitle = quizTitleParam,
        )
    )
    val uiState: StateFlow<StudentQuizUiState> = _uiState.asStateFlow()

    private val _effects = Channel<StudentQuizEffect>(Channel.BUFFERED)
    val effects: Flow<StudentQuizEffect> = _effects.receiveAsFlow()

    init {
        loadQuiz()
    }

    fun onRetryLoad() {
        loadQuiz()
    }

    fun loadQuiz() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoadingQuiz = true,
                    quizError = null,
                )
            }

            val attemptsResult = studentQuizRepository.getAttempts(enrollmentId)
            val attempts = (attemptsResult as? AppResult.Success)?.value ?: emptyList()
            val latestAttempt = latestSubmittedAttempt(publishedVersionId, attempts)
            val statusText = if (latestAttempt != null) "Selesai" else "Belum dikerjakan"
            val lastScore = formatScore(latestAttempt?.score, latestAttempt?.maxScore) ?: "-"

            when (val result = studentQuizRepository.getQuizDetail(quizId)) {
                is AppResult.Failure -> {
                    _uiState.update {
                        it.copy(
                            isLoadingQuiz = false,
                            quizError = formatError(result.error),
                        )
                    }
                }
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoadingQuiz = false,
                            quizVersion = result.value,
                            statusText = statusText,
                            lastScore = lastScore,
                        )
                    }
                }
            }
        }
    }

    fun onStartAttempt() {
        val currentState = _uiState.value
        if (currentState.isStarting || currentState.activeAttempt != null) {
            return
        }

        val versionId = currentState.quizVersion?.id.orEmpty().ifBlank { publishedVersionId }
        if (versionId.isBlank()) {
            _uiState.update { it.copy(startError = "ID Versi kuis tidak valid.") }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isStarting = true,
                    startError = null,
                )
            }

            when (val result = studentQuizRepository.startAttempt(
                enrollmentId = enrollmentId,
                quizVersionId = versionId,
                clientAttemptId = currentState.clientAttemptId,
            )) {
                is AppResult.Failure -> {
                    _uiState.update {
                        it.copy(
                            isStarting = false,
                            startError = formatError(result.error),
                        )
                    }
                }
                is AppResult.Success -> {
                    val attempt = result.value
                    _uiState.update {
                        it.copy(
                            isStarting = false,
                            activeAttempt = attempt,
                        )
                    }

                    if (attempt.status == "SUBMITTED") {
                        _effects.send(
                            StudentQuizEffect.NavigateToResult(
                                enrollmentId = enrollmentId,
                                attemptId = attempt.id,
                            )
                        )
                    }
                }
            }
        }
    }

    fun onSelectOption(questionId: String, optionId: String) {
        val currentState = _uiState.value
        if (currentState.isSubmitting || currentState.activeAttempt?.status == "SUBMITTED") {
            return
        }

        _uiState.update { state ->
            val updatedMap = state.userAnswers.toMutableMap()
            updatedMap[questionId] = optionId
            state.copy(userAnswers = updatedMap)
        }
    }

    fun onSubmitAttempt() {
        val currentState = _uiState.value
        val attempt = currentState.activeAttempt
        if (currentState.isSubmitting || attempt == null || attempt.status == "SUBMITTED") {
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSubmitting = true,
                    submitError = null,
                )
            }

            val answersList = currentState.userAnswers.map { (qId, optId) ->
                SubmittedQuizAnswer(
                    questionId = qId,
                    selectedOptionId = optId,
                )
            }

            when (val result = studentQuizRepository.submitAttempt(
                enrollmentId = enrollmentId,
                attemptId = attempt.id,
                answers = answersList,
            )) {
                is AppResult.Failure -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            submitError = formatError(result.error),
                        )
                    }
                }
                is AppResult.Success -> {
                    val submittedAttempt = result.value
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            activeAttempt = submittedAttempt,
                        )
                    }
                    _effects.send(
                        StudentQuizEffect.NavigateToResult(
                            enrollmentId = enrollmentId,
                            attemptId = submittedAttempt.id,
                        )
                    )
                }
            }
        }
    }

    fun onDismissStartError() {
        _uiState.update { it.copy(startError = null) }
    }

    fun onDismissSubmitError() {
        _uiState.update { it.copy(submitError = null) }
    }

    /** Saat attempt masih berjalan, keluar harus dikonfirmasi dulu karena jawaban belum tersimpan. */
    fun onBack() {
        val attempt = _uiState.value.activeAttempt
        if (attempt != null && attempt.status != "SUBMITTED") {
            _uiState.update { it.copy(showQuitDialog = true) }
            return
        }
        viewModelScope.launch {
            _effects.send(StudentQuizEffect.NavigateBack)
        }
    }

    fun onDismissQuitDialog() {
        _uiState.update { it.copy(showQuitDialog = false) }
    }

    fun onConfirmQuit() {
        _uiState.update { it.copy(showQuitDialog = false) }
        viewModelScope.launch {
            _effects.send(StudentQuizEffect.NavigateBack)
        }
    }

    fun onNextQuestion() {
        _uiState.update { state ->
            val lastIndex = ((state.quizVersion?.questions?.size ?: 0) - 1).coerceAtLeast(0)
            state.copy(currentQuestionIndex = (state.currentQuestionIndex + 1).coerceAtMost(lastIndex))
        }
    }

    fun onPreviousQuestion() {
        _uiState.update { state ->
            state.copy(currentQuestionIndex = (state.currentQuestionIndex - 1).coerceAtLeast(0))
        }
    }

    private fun formatError(error: AppError): String {
        return when (error) {
            AppError.Network -> "Gagal terhubung ke jaringan. Periksa koneksi internet Anda."
            AppError.Timeout -> "Koneksi waktu habis. Silakan coba lagi."
            is AppError.Api -> {
                when (error.httpStatus) {
                    400 -> error.message.ifBlank { "Permintaan tidak valid (400)." }
                    404 -> error.message.ifBlank { "Data kuis atau attempt tidak ditemukan (404)." }
                    409 -> error.message.ifBlank { "Gagal: Kesempatan kuis telah habis, attempt sudah dikumpulkan, atau status pendaftaran tidak aktif (409)." }
                    else -> error.message.ifBlank { "Terjadi kesalahan pada server (${error.httpStatus})." }
                }
            }
            AppError.Unexpected -> "Terjadi kesalahan sistem tidak terduga."
        }
    }

    class Factory(
        private val enrollmentId: String,
        private val quizId: String,
        private val publishedVersionId: String,
        private val studentQuizRepository: StudentQuizRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
            val savedStateHandle = extras.createSavedStateHandle()
            return StudentQuizViewModel(
                enrollmentId = enrollmentId,
                quizId = quizId,
                publishedVersionId = publishedVersionId,
                studentQuizRepository = studentQuizRepository,
                savedStateHandle = savedStateHandle,
            ) as T
        }
    }
}
