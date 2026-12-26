package com.example.ocula_app.feature.teacher.topics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ocula_app.core.common.AppError
import com.example.ocula_app.core.common.AppResult
import com.example.ocula_app.core.common.UiState
import com.example.ocula_app.domain.model.Material
import com.example.ocula_app.domain.model.Quiz
import com.example.ocula_app.domain.model.Topic
import com.example.ocula_app.domain.repository.TeacherContentRepository
import com.example.ocula_app.domain.repository.TeacherQuizRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class TopicDetailData(
    val subjectTitle: String,
    val topic: Topic,
    val materials: List<Material>,
    val quizzes: List<Quiz>,
)

class TeacherTopicDetailViewModel(
    val spaceId: String,
    val subjectId: String,
    val topicId: String,
    private val contentRepository: TeacherContentRepository,
    private val quizRepository: TeacherQuizRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<TopicDetailData>>(UiState.Loading)
    val uiState: StateFlow<UiState<TopicDetailData>> = _uiState.asStateFlow()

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
            val materialsResult = contentRepository.getMaterials(topicId)
            val quizzesResult = quizRepository.getQuizzes(topicId)
            _uiState.value = when {
                subjectsResult is AppResult.Failure -> UiState.Error(subjectsResult.error)
                topicsResult is AppResult.Failure -> UiState.Error(topicsResult.error)
                materialsResult is AppResult.Failure -> UiState.Error(materialsResult.error)
                quizzesResult is AppResult.Failure -> UiState.Error(quizzesResult.error)
                subjectsResult is AppResult.Success &&
                    topicsResult is AppResult.Success &&
                    materialsResult is AppResult.Success &&
                    quizzesResult is AppResult.Success -> {
                    val subject = subjectsResult.value.firstOrNull { it.id == subjectId }
                    val topic = topicsResult.value.firstOrNull { it.id == topicId }
                    if (subject == null || topic == null) {
                        UiState.Empty
                    } else {
                        UiState.Content(
                            TopicDetailData(
                                subjectTitle = subject.title,
                                topic = topic,
                                materials = materialsResult.value.sortedBy { it.position },
                                quizzes = quizzesResult.value,
                            ),
                        )
                    }
                }
                else -> UiState.Error(AppError.Unexpected)
            }
        }
    }

    fun renameTopic(title: String, onDone: () -> Unit) {
        viewModelScope.launch {
            _actionError.value = null
            when (val result = contentRepository.updateTopic(topicId = topicId, title = title.trim())) {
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
        private val topicId: String,
        private val contentRepository: TeacherContentRepository,
        private val quizRepository: TeacherQuizRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TeacherTopicDetailViewModel(
                spaceId, subjectId, topicId, contentRepository, quizRepository,
            ) as T
        }
    }
}
