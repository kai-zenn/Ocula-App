package com.example.ocula_app.feature.teacher.spaces

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ocula_app.core.common.AppError
import com.example.ocula_app.core.common.AppResult
import com.example.ocula_app.core.common.UiState
import com.example.ocula_app.domain.model.LearningSpace
import com.example.ocula_app.domain.repository.TeacherSpaceRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class TeacherSpacesViewModel(
    private val spaceRepository: TeacherSpaceRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<List<LearningSpace>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<LearningSpace>>> = _uiState.asStateFlow()

    // Jumlah pelajar aktif per ruang (enrollment yang belum berakhir), key = spaceId.
    private val _studentCounts = MutableStateFlow<Map<String, Int>>(emptyMap())
    val studentCounts: StateFlow<Map<String, Int>> = _studentCounts.asStateFlow()

    private val _isCreating = MutableStateFlow(false)
    val isCreating: StateFlow<Boolean> = _isCreating.asStateFlow()

    private val _createError = MutableStateFlow<AppError?>(null)
    val createError: StateFlow<AppError?> = _createError.asStateFlow()

    init {
        loadSpaces()
    }

    fun loadSpaces() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            when (val result = spaceRepository.getLearningSpaces()) {
                is AppResult.Success -> {
                    val spaces = result.value
                    _uiState.value = if (spaces.isEmpty()) UiState.Empty else UiState.Content(spaces)
                    loadStudentCounts(spaces)
                }
                is AppResult.Failure -> {
                    _uiState.value = UiState.Error(result.error)
                }
            }
        }
    }

    private suspend fun loadStudentCounts(spaces: List<LearningSpace>) {
        val counts = coroutineScope {
            spaces.map { space ->
                async {
                    val active = when (val result = spaceRepository.getStudents(space.id)) {
                        is AppResult.Success -> result.value.count { it.enrollment.endedAt == null }
                        is AppResult.Failure -> 0
                    }
                    space.id to active
                }
            }.awaitAll()
        }
        _studentCounts.value = counts.toMap()
    }

    fun createSpace(name: String, onCreated: () -> Unit) {
        viewModelScope.launch {
            _isCreating.value = true
            _createError.value = null
            when (val result = spaceRepository.createLearningSpace(name = name.trim(), description = null)) {
                is AppResult.Success -> {
                    _isCreating.value = false
                    onCreated()
                    loadSpaces()
                }
                is AppResult.Failure -> {
                    _createError.value = result.error
                    _isCreating.value = false
                }
            }
        }
    }

    class Factory(
        private val repository: TeacherSpaceRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TeacherSpacesViewModel(repository) as T
        }
    }
}
