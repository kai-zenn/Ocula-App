package com.example.ocula_app.feature.teacher.subjects

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ocula_app.core.common.AppError
import com.example.ocula_app.core.common.AppResult
import com.example.ocula_app.core.common.UiState
import com.example.ocula_app.domain.model.ContentStatus
import com.example.ocula_app.domain.model.Subject
import com.example.ocula_app.domain.model.Topic
import com.example.ocula_app.domain.repository.TeacherContentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SubjectDetailData(
    val subject: Subject,
    val topics: List<Topic>,
)

class TeacherSubjectDetailViewModel(
    val spaceId: String,
    val subjectId: String,
    private val contentRepository: TeacherContentRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<SubjectDetailData>>(UiState.Loading)
    val uiState: StateFlow<UiState<SubjectDetailData>> = _uiState.asStateFlow()

    private val _actionError = MutableStateFlow<AppError?>(null)
    val actionError: StateFlow<AppError?> = _actionError.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            val subjectsResult = contentRepository.getSubjects(spaceId)
            val topicsResult = contentRepository.getTopics(subjectId)
            _uiState.value = when {
                subjectsResult is AppResult.Failure -> UiState.Error(subjectsResult.error)
                topicsResult is AppResult.Failure -> UiState.Error(topicsResult.error)
                subjectsResult is AppResult.Success && topicsResult is AppResult.Success -> {
                    val subject = subjectsResult.value.firstOrNull { it.id == subjectId }
                    if (subject == null) {
                        UiState.Empty
                    } else {
                        UiState.Content(
                            SubjectDetailData(
                                subject = subject,
                                topics = topicsResult.value
                                    .filter { it.status == ContentStatus.ACTIVE }
                                    .sortedBy { it.position },
                            ),
                        )
                    }
                }
                else -> UiState.Error(AppError.Unexpected)
            }
        }
    }

    fun renameSubject(title: String, onDone: () -> Unit) {
        viewModelScope.launch {
            _actionError.value = null
            when (val result = contentRepository.updateSubject(subjectId = subjectId, title = title.trim())) {
                is AppResult.Success -> {
                    onDone()
                    load()
                }
                is AppResult.Failure -> _actionError.value = result.error
            }
        }
    }

    fun createTopic(title: String, onDone: () -> Unit) {
        viewModelScope.launch {
            _actionError.value = null
            when (val result = contentRepository.createTopic(subjectId = subjectId, title = title.trim(), description = null)) {
                is AppResult.Success -> {
                    onDone()
                    load()
                }
                is AppResult.Failure -> _actionError.value = result.error
            }
        }
    }

    class Factory(
        private val spaceId: String,
        private val subjectId: String,
        private val repository: TeacherContentRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TeacherSubjectDetailViewModel(spaceId, subjectId, repository) as T
        }
    }
}
