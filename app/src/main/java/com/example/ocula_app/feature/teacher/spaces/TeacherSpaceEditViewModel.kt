package com.example.ocula_app.feature.teacher.spaces

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ocula_app.core.common.AppError
import com.example.ocula_app.core.common.AppResult
import com.example.ocula_app.domain.model.SpaceStatus
import com.example.ocula_app.domain.repository.TeacherSpaceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class TeacherSpaceEditViewModel(
    val spaceId: String?,
    private val spaceRepository: TeacherSpaceRepository,
) : ViewModel() {

    private val _name = MutableStateFlow("")
    val name: StateFlow<String> = _name.asStateFlow()

    private val _description = MutableStateFlow("")
    val description: StateFlow<String> = _description.asStateFlow()

    private val _status = MutableStateFlow(SpaceStatus.ACTIVE)
    val status: StateFlow<SpaceStatus> = _status.asStateFlow()

    private val _nameError = MutableStateFlow<String?>(null)
    val nameError: StateFlow<String?> = _nameError.asStateFlow()

    private val _isLoading = MutableStateFlow(spaceId != null)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _saveError = MutableStateFlow<AppError?>(null)
    val saveError: StateFlow<AppError?> = _saveError.asStateFlow()

    private val _saveSuccess = MutableStateFlow(false)
    val saveSuccess: StateFlow<Boolean> = _saveSuccess.asStateFlow()

    init {
        if (!spaceId.isNullOrBlank()) {
            loadSpace(spaceId)
        }
    }

    private fun loadSpace(id: String) {
        viewModelScope.launch {
            _isLoading.value = true
            when (val result = spaceRepository.getLearningSpace(id)) {
                is AppResult.Success -> {
                    _name.value = result.value.name
                    _description.value = result.value.description.orEmpty()
                    _status.value = result.value.status
                }
                is AppResult.Failure -> {
                    _saveError.value = result.error
                }
            }
            _isLoading.value = false
        }
    }

    fun onNameChanged(value: String) {
        _name.value = value
        validateName(value)
    }

    fun onDescriptionChanged(value: String) {
        _description.value = value
    }

    fun onStatusChanged(value: SpaceStatus) {
        _status.value = value
    }

    private fun validateName(value: String): Boolean {
        val trimmed = value.trim()
        return when {
            trimmed.isBlank() -> {
                _nameError.value = "Nama ruang belajar tidak boleh kosong"
                false
            }
            trimmed.length > 150 -> {
                _nameError.value = "Nama ruang belajar maksimal 150 karakter (${trimmed.length}/150)"
                false
            }
            else -> {
                _nameError.value = null
                true
            }
        }
    }

    fun save() {
        if (!validateName(_name.value)) return

        viewModelScope.launch {
            _isSaving.value = true
            _saveError.value = null

            val result = if (spaceId.isNullOrBlank()) {
                spaceRepository.createLearningSpace(
                    name = _name.value.trim(),
                    description = _description.value.ifBlank { null },
                )
            } else {
                spaceRepository.updateLearningSpace(
                    id = spaceId,
                    name = _name.value.trim(),
                    description = _description.value.trim(),
                    status = _status.value,
                )
            }

            _isSaving.value = false
            when (result) {
                is AppResult.Success -> {
                    _saveSuccess.value = true
                }
                is AppResult.Failure -> {
                    _saveError.value = result.error
                }
            }
        }
    }

    class Factory(
        private val spaceId: String?,
        private val repository: TeacherSpaceRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TeacherSpaceEditViewModel(spaceId, repository) as T
        }
    }
}
