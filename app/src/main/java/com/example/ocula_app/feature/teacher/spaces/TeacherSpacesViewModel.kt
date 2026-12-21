package com.example.ocula_app.feature.teacher.spaces

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ocula_app.core.common.AppResult
import com.example.ocula_app.core.common.UiState
import com.example.ocula_app.domain.model.LearningSpace
import com.example.ocula_app.domain.model.SpaceStatus
import com.example.ocula_app.domain.repository.TeacherSpaceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class SpaceFilter {
    ALL,
    ACTIVE,
    ARCHIVED,
}

class TeacherSpacesViewModel(
    private val spaceRepository: TeacherSpaceRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<List<LearningSpace>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<LearningSpace>>> = _uiState.asStateFlow()

    private val _filter = MutableStateFlow(SpaceFilter.ALL)
    val filter: StateFlow<SpaceFilter> = _filter.asStateFlow()

    private val _allSpaces = MutableStateFlow<List<LearningSpace>>(emptyList())

    init {
        loadSpaces()
    }

    fun loadSpaces() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            when (val result = spaceRepository.getLearningSpaces()) {
                is AppResult.Success -> {
                    _allSpaces.value = result.value
                    applyFilter()
                }
                is AppResult.Failure -> {
                    _uiState.value = UiState.Error(result.error)
                }
            }
        }
    }

    fun setFilter(filter: SpaceFilter) {
        _filter.value = filter
        applyFilter()
    }

    private fun applyFilter() {
        val spaces = _allSpaces.value
        val filtered = when (_filter.value) {
            SpaceFilter.ALL -> spaces
            SpaceFilter.ACTIVE -> spaces.filter { it.status == SpaceStatus.ACTIVE }
            SpaceFilter.ARCHIVED -> spaces.filter { it.status == SpaceStatus.ARCHIVED }
        }

        _uiState.value = if (filtered.isEmpty()) {
            UiState.Empty
        } else {
            UiState.Content(filtered)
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
