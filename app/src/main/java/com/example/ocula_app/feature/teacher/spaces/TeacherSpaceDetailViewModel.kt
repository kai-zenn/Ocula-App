package com.example.ocula_app.feature.teacher.spaces

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ocula_app.core.common.AppError
import com.example.ocula_app.core.common.AppResult
import com.example.ocula_app.core.common.UiState
import com.example.ocula_app.domain.model.ContentStatus
import com.example.ocula_app.domain.model.LearningSpace
import com.example.ocula_app.domain.model.Subject
import com.example.ocula_app.domain.repository.TeacherContentRepository
import com.example.ocula_app.domain.repository.TeacherSpaceRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SubjectSummary(
    val subject: Subject,
    val topicCount: Int,
)

class TeacherSpaceDetailViewModel(
    val spaceId: String,
    private val spaceRepository: TeacherSpaceRepository,
    private val contentRepository: TeacherContentRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<LearningSpace>>(UiState.Loading)
    val uiState: StateFlow<UiState<LearningSpace>> = _uiState.asStateFlow()

    private val _subjects = MutableStateFlow<List<SubjectSummary>>(emptyList())
    val subjects: StateFlow<List<SubjectSummary>> = _subjects.asStateFlow()

    init {
        loadSpace()
        loadSubjects()
    }

    fun loadSpace() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            when (val result = spaceRepository.getLearningSpace(spaceId)) {
                is AppResult.Success -> {
                    _uiState.value = UiState.Content(result.value)
                }
                is AppResult.Failure -> {
                    _uiState.value = UiState.Error(result.error)
                }
            }
        }
    }

    fun loadSubjects() {
        viewModelScope.launch {
            val activeSubjects: List<Subject> = when (val result = contentRepository.getSubjects(spaceId)) {
                is AppResult.Success -> result.value
                    .filter { it.status == ContentStatus.ACTIVE }
                    .sortedBy { it.position }
                is AppResult.Failure -> emptyList()
            }
            _subjects.value = coroutineScope {
                activeSubjects.map { subject ->
                    async {
                        val count = when (val topics = contentRepository.getTopics(subject.id)) {
                            is AppResult.Success -> topics.value.count { it.status == ContentStatus.ACTIVE }
                            is AppResult.Failure -> 0
                        }
                        SubjectSummary(subject = subject, topicCount = count)
                    }
                }.awaitAll()
            }
        }
    }

    class Factory(
        private val spaceId: String,
        private val spaceRepository: TeacherSpaceRepository,
        private val contentRepository: TeacherContentRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TeacherSpaceDetailViewModel(spaceId, spaceRepository, contentRepository) as T
        }
    }
}
