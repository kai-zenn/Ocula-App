package com.example.ocula_app.feature.teacher.spaces

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ocula_app.core.common.AppError
import com.example.ocula_app.core.common.AppResult
import com.example.ocula_app.core.common.UiState
import com.example.ocula_app.domain.model.LearningSpace
import com.example.ocula_app.domain.model.SpaceStatus
import com.example.ocula_app.domain.repository.TeacherSpaceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class TeacherSpaceDetailViewModel(
    val spaceId: String,
    private val spaceRepository: TeacherSpaceRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<LearningSpace>>(UiState.Loading)
    val uiState: StateFlow<UiState<LearningSpace>> = _uiState.asStateFlow()

    private val _actionError = MutableStateFlow<AppError?>(null)
    val actionError: StateFlow<AppError?> = _actionError.asStateFlow()

    private val _isUpdating = MutableStateFlow(false)
    val isUpdating: StateFlow<Boolean> = _isUpdating.asStateFlow()

    init {
        loadSpace()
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

    fun toggleArchiveStatus() {
        val currentSpace = (uiState.value as? UiState.Content)?.value ?: return
        val newStatus = if (currentSpace.status == SpaceStatus.ACTIVE) {
            SpaceStatus.ARCHIVED
        } else {
            SpaceStatus.ACTIVE
        }

        viewModelScope.launch {
            _isUpdating.value = true
            _actionError.value = null

            when (val result = spaceRepository.updateLearningSpace(id = spaceId, status = newStatus)) {
                is AppResult.Success -> {
                    _uiState.value = UiState.Content(result.value)
                }
                is AppResult.Failure -> {
                    _actionError.value = result.error
                }
            }
            _isUpdating.value = false
        }
    }

    class Factory(
        private val spaceId: String,
        private val repository: TeacherSpaceRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TeacherSpaceDetailViewModel(spaceId, repository) as T
        }
    }
}
