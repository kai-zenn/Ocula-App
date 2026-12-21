package com.example.ocula_app.feature.student.subjects

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ocula_app.core.common.AppError
import com.example.ocula_app.core.common.AppResult
import com.example.ocula_app.domain.repository.StudentContentRepository
import com.example.ocula_app.domain.repository.StudentProgressRepository
import com.example.ocula_app.domain.repository.StudentQuizRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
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
    private val studentContentRepository: StudentContentRepository,
    private val studentQuizRepository: StudentQuizRepository,
    private val studentProgressRepository: StudentProgressRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        StudentSubjectsUiState(
            spaceId = spaceId,
            enrollmentId = enrollmentId,
        )
    )
    val uiState: StateFlow<StudentSubjectsUiState> = _uiState.asStateFlow()

    private val _effects = Channel<StudentSubjectsEffect>(Channel.BUFFERED)
    val effects: Flow<StudentSubjectsEffect> = _effects.receiveAsFlow()

    private var loadTopicsJob: Job? = null
    private var loadContentJob: Job? = null

    init {
        loadInitial()
    }

    fun onRefresh() {
        loadInitial()
    }

    fun refreshProgressOnly() {
        viewModelScope.launch {
            when (val progressResult = studentProgressRepository.getLearningProgress(enrollmentId)) {
                is AppResult.Success -> {
                    val statusMap = progressResult.value.materials.associate { it.materialId to it.status }
                    _uiState.update {
                        it.copy(materialStatusById = statusMap)
                    }
                }
                is AppResult.Failure -> {
                    // Mengabaikan error refresh progres agar tidak mengganggu state tampilan utama
                }
            }
        }
    }

    fun loadInitial() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoadingSubjects = true,
                    errorMessage = null,
                    topicErrorMessage = null,
                )
            }

            val progressResult = studentProgressRepository.getLearningProgress(enrollmentId)
            val statusMap = if (progressResult is AppResult.Success) {
                progressResult.value.materials.associate { it.materialId to it.status }
            } else {
                emptyMap()
            }

            when (val subjectsResult = studentContentRepository.getSubjects(spaceId)) {
                is AppResult.Success -> {
                    val subjectsList = subjectsResult.value
                    val currentSelectedId = _uiState.value.selectedSubjectId
                    val targetSubjectId = if (subjectsList.any { it.id == currentSelectedId }) {
                        currentSelectedId
                    } else {
                        subjectsList.firstOrNull()?.id
                    }

                    _uiState.update {
                        it.copy(
                            isLoadingSubjects = false,
                            subjects = subjectsList,
                            materialStatusById = statusMap,
                            selectedSubjectId = targetSubjectId,
                        )
                    }

                    if (targetSubjectId != null) {
                        loadTopicsForSubject(targetSubjectId)
                    } else {
                        _uiState.update {
                            it.copy(
                                topics = emptyList(),
                                selectedTopicId = null,
                                materials = emptyList(),
                                quizzes = emptyList(),
                            )
                        }
                    }
                }
                is AppResult.Failure -> {
                    _uiState.update {
                        it.copy(
                            isLoadingSubjects = false,
                            materialStatusById = statusMap,
                            errorMessage = formatError(subjectsResult.error),
                        )
                    }
                }
            }
        }
    }

    fun onSelectSubject(subjectId: String) {
        if (_uiState.value.selectedSubjectId == subjectId &&
            _uiState.value.topicErrorMessage == null &&
            _uiState.value.topics.isNotEmpty()
        ) {
            return
        }
        _uiState.update { it.copy(selectedSubjectId = subjectId) }
        loadTopicsForSubject(subjectId)
    }

    private fun loadTopicsForSubject(subjectId: String) {
        loadTopicsJob?.cancel()
        loadContentJob?.cancel()

        loadTopicsJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoadingTopics = true,
                    topics = emptyList(),
                    selectedTopicId = null,
                    materials = emptyList(),
                    quizzes = emptyList(),
                    topicErrorMessage = null,
                )
            }

            when (val topicsResult = studentContentRepository.getTopics(subjectId)) {
                is AppResult.Success -> {
                    val topicsList = topicsResult.value
                    val firstTopicId = topicsList.firstOrNull()?.id

                    _uiState.update {
                        it.copy(
                            isLoadingTopics = false,
                            topics = topicsList,
                            selectedTopicId = firstTopicId,
                        )
                    }

                    if (firstTopicId != null) {
                        loadContentForTopic(firstTopicId)
                    }
                }
                is AppResult.Failure -> {
                    _uiState.update {
                        it.copy(
                            isLoadingTopics = false,
                            topicErrorMessage = formatError(topicsResult.error),
                        )
                    }
                }
            }
        }
    }

    fun onSelectTopic(topicId: String) {
        _uiState.update { it.copy(selectedTopicId = topicId) }
        loadContentForTopic(topicId)
    }

    private fun loadContentForTopic(topicId: String) {
        loadContentJob?.cancel()

        loadContentJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoadingTopicContent = true,
                    materials = emptyList(),
                    quizzes = emptyList(),
                    topicErrorMessage = null,
                )
            }

            val materialsDeferred = async { studentContentRepository.getMaterials(topicId) }
            val quizzesDeferred = async { studentQuizRepository.getQuizzes(topicId) }

            val materialsResult = materialsDeferred.await()
            val quizzesResult = quizzesDeferred.await()

            val materials = if (materialsResult is AppResult.Success) materialsResult.value else emptyList()
            val quizzes = if (quizzesResult is AppResult.Success) quizzesResult.value else emptyList()

            val topicError = when {
                materialsResult is AppResult.Failure -> formatError(materialsResult.error)
                quizzesResult is AppResult.Failure -> formatError(quizzesResult.error)
                else -> null
            }

            _uiState.update {
                it.copy(
                    isLoadingTopicContent = false,
                    materials = materials,
                    quizzes = quizzes,
                    topicErrorMessage = topicError,
                )
            }
        }
    }

    fun onBack() {
        viewModelScope.launch {
            _effects.send(StudentSubjectsEffect.NavigateBack)
        }
    }

    fun onOpenMaterial(materialId: String) {
        viewModelScope.launch {
            _effects.send(
                StudentSubjectsEffect.NavigateToMaterial(
                    enrollmentId = enrollmentId,
                    materialId = materialId,
                )
            )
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

    fun onDismissError() {
        _uiState.update {
            it.copy(
                errorMessage = null,
                topicErrorMessage = null,
            )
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
        private val enrollmentId: String,
        private val studentContentRepository: StudentContentRepository,
        private val studentQuizRepository: StudentQuizRepository,
        private val studentProgressRepository: StudentProgressRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return StudentSubjectsViewModel(
                spaceId = spaceId,
                enrollmentId = enrollmentId,
                studentContentRepository = studentContentRepository,
                studentQuizRepository = studentQuizRepository,
                studentProgressRepository = studentProgressRepository,
            ) as T
        }
    }
}
