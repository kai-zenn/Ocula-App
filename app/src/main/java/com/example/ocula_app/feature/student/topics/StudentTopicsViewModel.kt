package com.example.ocula_app.feature.student.topics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ocula_app.core.common.AppError
import com.example.ocula_app.core.common.AppResult
import com.example.ocula_app.domain.model.MaterialProgressStatus
import com.example.ocula_app.domain.model.QuizAttemptResult
import com.example.ocula_app.domain.model.Topic
import com.example.ocula_app.domain.repository.StudentContentRepository
import com.example.ocula_app.domain.repository.StudentProgressRepository
import com.example.ocula_app.domain.repository.StudentQuizRepository
import com.example.ocula_app.feature.student.common.formatScore
import com.example.ocula_app.feature.student.common.latestSubmittedAttempt
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class StudentTopicsViewModel(
    val spaceId: String,
    val subjectId: String,
    val enrollmentId: String,
    private val studentContentRepository: StudentContentRepository,
    private val studentQuizRepository: StudentQuizRepository,
    private val studentProgressRepository: StudentProgressRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        StudentTopicsUiState(
            spaceId = spaceId,
            subjectId = subjectId,
            enrollmentId = enrollmentId,
            isLoading = true,
        )
    )
    val uiState: StateFlow<StudentTopicsUiState> = _uiState.asStateFlow()

    private val _effects = Channel<StudentTopicsEffect>(Channel.BUFFERED)
    val effects: Flow<StudentTopicsEffect> = _effects.receiveAsFlow()

    init {
        loadTopics()
    }

    fun onRefresh() {
        loadTopics()
    }

    fun loadTopics() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val progress = (studentProgressRepository.getLearningProgress(enrollmentId) as? AppResult.Success)?.value
            val statusById: Map<String, MaterialProgressStatus> =
                progress?.materials?.associate { it.materialId to it.status } ?: emptyMap()
            val attempts: List<QuizAttemptResult> =
                (studentQuizRepository.getAttempts(enrollmentId) as? AppResult.Success)?.value ?: emptyList()

            val subjectsResult = studentContentRepository.getSubjects(spaceId)
            val subjectTitle = (subjectsResult as? AppResult.Success)
                ?.value
                ?.firstOrNull { it.id == subjectId }
                ?.title
                ?: ""

            val topicsResult = studentContentRepository.getTopics(subjectId)
            val topics: List<Topic> = (topicsResult as? AppResult.Success)?.value ?: emptyList()

            val failure: AppError? = (subjectsResult as? AppResult.Failure)?.error
                ?: (topicsResult as? AppResult.Failure)?.error

            val sections = topics
                .map { topic -> async { buildSection(topic, statusById, attempts) } }
                .awaitAll()

            _uiState.update {
                it.copy(
                    isLoading = false,
                    subjectTitle = subjectTitle,
                    sections = sections,
                    errorMessage = failure?.let { err -> formatError(err) },
                )
            }
        }
    }

    private suspend fun buildSection(
        topic: Topic,
        statusById: Map<String, MaterialProgressStatus>,
        attempts: List<QuizAttemptResult>,
    ): TopicSection {
        val materials = (studentContentRepository.getMaterials(topic.id) as? AppResult.Success)?.value ?: emptyList()
        val quizzes = (studentQuizRepository.getQuizzes(topic.id) as? AppResult.Success)?.value ?: emptyList()

        return TopicSection(
            topicId = topic.id,
            title = topic.title,
            materials = materials.map { material ->
                val status = statusById[material.id]
                TopicMaterialRow(
                    materialId = material.id,
                    title = material.title,
                    isCompleted = status == MaterialProgressStatus.COMPLETED,
                    isStarted = status == MaterialProgressStatus.IN_PROGRESS,
                )
            },
            quizzes = quizzes.map { quiz ->
                val attempt = latestSubmittedAttempt(quiz.publishedVersionId, attempts)
                TopicQuizRow(
                    quizId = quiz.id,
                    publishedVersionId = quiz.publishedVersionId,
                    title = quiz.title,
                    isDone = attempt != null,
                    scoreText = attempt?.let { formatScore(it.score, it.maxScore) },
                )
            },
        )
    }

    fun onOpenMaterial(materialId: String) {
        viewModelScope.launch {
            _effects.send(StudentTopicsEffect.NavigateToMaterial(enrollmentId, materialId))
        }
    }

    fun onOpenQuiz(quizId: String, publishedVersionId: String, title: String) {
        viewModelScope.launch {
            _effects.send(StudentTopicsEffect.NavigateToQuiz(enrollmentId, quizId, publishedVersionId, title))
        }
    }

    fun onBack() {
        viewModelScope.launch {
            _effects.send(StudentTopicsEffect.NavigateBack)
        }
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
        private val subjectId: String,
        private val enrollmentId: String,
        private val studentContentRepository: StudentContentRepository,
        private val studentQuizRepository: StudentQuizRepository,
        private val studentProgressRepository: StudentProgressRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return StudentTopicsViewModel(
                spaceId = spaceId,
                subjectId = subjectId,
                enrollmentId = enrollmentId,
                studentContentRepository = studentContentRepository,
                studentQuizRepository = studentQuizRepository,
                studentProgressRepository = studentProgressRepository,
            ) as T
        }
    }
}
