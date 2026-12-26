package com.example.ocula_app.feature.teacher.students

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ocula_app.core.common.AppError
import com.example.ocula_app.core.common.AppResult
import com.example.ocula_app.core.common.UiState
import com.example.ocula_app.domain.model.LearningSpaceStudent
import com.example.ocula_app.domain.repository.TeacherSpaceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class TeacherStudentsViewModel(
    val spaceId: String,
    private val spaceRepository: TeacherSpaceRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<List<LearningSpaceStudent>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<LearningSpaceStudent>>> = _uiState.asStateFlow()

    private val _removingEnrollmentId = MutableStateFlow<String?>(null)
    val removingEnrollmentId: StateFlow<String?> = _removingEnrollmentId.asStateFlow()

    private val _actionError = MutableStateFlow<AppError?>(null)
    val actionError: StateFlow<AppError?> = _actionError.asStateFlow()

    private val _spaceName = MutableStateFlow<String?>(null)
    val spaceName: StateFlow<String?> = _spaceName.asStateFlow()

    init {
        loadStudents()
        loadSpaceName()
    }

    private fun loadSpaceName() {
        viewModelScope.launch {
            when (val result = spaceRepository.getLearningSpace(spaceId)) {
                is AppResult.Success -> _spaceName.value = result.value.name
                is AppResult.Failure -> Unit
            }
        }
    }

    fun loadStudents() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            when (val result = spaceRepository.getStudents(spaceId)) {
                is AppResult.Success -> {
                    val list = result.value
                    _uiState.value = if (list.isEmpty()) UiState.Empty else UiState.Content(list)
                }
                is AppResult.Failure -> {
                    _uiState.value = UiState.Error(result.error)
                }
            }
        }
    }

    fun removeStudent(enrollmentId: String) {
        viewModelScope.launch {
            _removingEnrollmentId.value = enrollmentId
            _actionError.value = null
            when (val result = spaceRepository.removeStudent(enrollmentId)) {
                is AppResult.Success -> {
                    loadStudents()
                }
                is AppResult.Failure -> {
                    _actionError.value = result.error
                }
            }
            _removingEnrollmentId.value = null
        }
    }

    class Factory(
        private val spaceId: String,
        private val repository: TeacherSpaceRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TeacherStudentsViewModel(spaceId, repository) as T
        }
    }
}
