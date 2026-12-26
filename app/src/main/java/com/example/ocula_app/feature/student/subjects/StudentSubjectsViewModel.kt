package com.example.ocula_app.feature.student.subjects

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ocula_app.core.common.AppError
import com.example.ocula_app.core.common.AppResult
import com.example.ocula_app.domain.repository.StudentContentRepository
import com.example.ocula_app.domain.repository.StudentQuizRepository
import com.example.ocula_app.domain.repository.StudentSpaceRepository
import com.example.ocula_app.feature.student.common.formatScore
import com.example.ocula_app.feature.student.common.latestSubmittedAttempt
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class StudentSubjectsViewModel(
    val spaceId: String,
    val enrollmentId: String,
    private val studentSpaceRepository: StudentSpaceRepository,
    private val studentContentRepository: StudentContentRepository,
    private val studentQuizRepository: StudentQuizRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        StudentSubjectsUiState(
            spaceId = spaceId,
            enrollmentId = enrollmentId,
            isLoading = true,
        )
    )
    val uiState: StateFlow<StudentSubjectsUiState> = _uiState.asStateFlow()

    private val _effects = Channel<StudentSubjectsEffect>(Channel.BUFFERED)
    val effects: Flow<StudentSubjectsEffect> = _effects.receiveAsFlow()

    private var quizJob: Job? = null

    init {
        loadRoom()
    }

    fun onRefresh() {
        loadRoom()
    }

    fun loadRoom() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val spaceName = (studentSpaceRepository.getLearningSpaces() as? AppResult.Success)
                ?.value
                ?.firstOrNull { it.id == spaceId }
                ?.name
                ?: ""

            when (val subjectsResult = studentContentRepository.getSubjects(spaceId)) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            spaceName = spaceName,
                            subjects = subjectsResult.value,
                        )
                    }
                    loadQuizzes()
                }
                is AppResult.Failure -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            spaceName = spaceName,
                            errorMessage = formatError(subjectsResult.error),
                        )
                    }
                }
            }
        }
    }

    /** Mengumpulkan kuis dari semua topik di ruang ini, lalu menandai yang sudah dikumpulkan. */
    private fun loadQuizzes() {
        quizJob?.cancel()
        quizJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoadingQuizzes = true, quizzesError = null) }

            val attemptsResult = studentQuizRepository.getAttempts(enrollmentId)
            val attempts = (attemptsResult as? AppResult.Success)?.value ?: emptyList()
            var firstError: AppError? = (attemptsResult as? AppResult.Failure)?.error

            val items = mutableListOf<StudentRoomQuizItem>()
            for (subject in _uiState.value.subjects) {
                val topicsResult = studentContentRepository.getTopics(subject.id)
                if (topicsResult is AppResult.Failure && firstError == null) {
                    firstError = topicsResult.error
                }
                val topics = (topicsResult as? AppResult.Success)?.value ?: emptyList()

                for (topic in topics) {
                    val quizzesResult = studentQuizRepository.getQuizzes(topic.id)
                    if (quizzesResult is AppResult.Failure && firstError == null) {
                        firstError = quizzesResult.error
                    }
                    val quizzes = (quizzesResult as? AppResult.Success)?.value ?: emptyList()

                    for (quiz in quizzes) {
                        val attempt = latestSubmittedAttempt(quiz.publishedVersionId, attempts)
                        items += StudentRoomQuizItem(
                            quizId = quiz.id,
                            publishedVersionId = quiz.publishedVersionId,
                            title = quiz.title,
                            subjectTitle = subject.title,
                            topicTitle = topic.title,
                            isDone = attempt != null,
                            scoreText = attempt?.let { formatScore(it.score, it.maxScore) },
                        )
                    }
                }
            }

            _uiState.update {
                it.copy(
                    isLoadingQuizzes = false,
                    quizItems = items,
                    quizzesError = firstError?.let { err -> formatError(err) },
                )
            }
        }
    }

    fun onSelectTab(tab: StudentRoomTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun onOpenSubject(subjectId: String) {
        viewModelScope.launch {
            _effects.send(StudentSubjectsEffect.NavigateToTopics(spaceId, subjectId, enrollmentId))
        }
    }

    fun onOpenQuiz(quizId: String, publishedVersionId: String) {
        viewModelScope.launch {
            _effects.send(
                StudentSubjectsEffect.NavigateToQuiz(
                    enrollmentId = enrollmentId,
                    quizId = quizId,
                    publishedVersionId = publishedVersionId,
                )
            )
        }
    }

    fun onBack() {
        viewModelScope.launch {
            _effects.send(StudentSubjectsEffect.NavigateBack)
        }
    }

    fun onDismissError() {
        _uiState.update { it.copy(errorMessage = null, quizzesError = null) }
    }

    private fun formatError(error: AppError): String {
        return when (error) {
            AppError.Network -> "Gagal terhubung ke jaringan. Periksa koneksi internet Anda."
            AppError.Timeout -> "Koneksi waktu habis. Silakan coba lagi."
            is AppError.Api -> {
                when (error.httpStatus) {
                    400 -> error.message.ifBlank { "Permintaan tidak valid (400)." }
                    404 -> error.message.ifBlank { "Data tidak ditemukan (404)." }
                    else -> error.message.ifBlank { "Terjadi kesalahan pada server (${error.httpStatus})." }
                }
            }
            AppError.Unexpected -> "Terjadi kesalahan sistem tidak terduga."
        }
    }

    class Factory(
        private val spaceId: String,
        private val enrollmentId: String,
        private val studentSpaceRepository: StudentSpaceRepository,
        private val studentContentRepository: StudentContentRepository,
        private val studentQuizRepository: StudentQuizRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return StudentSubjectsViewModel(
                spaceId = spaceId,
                enrollmentId = enrollmentId,
                studentSpaceRepository = studentSpaceRepository,
                studentContentRepository = studentContentRepository,
                studentQuizRepository = studentQuizRepository,
            ) as T
        }
    }
}
