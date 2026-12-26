package com.example.ocula_app.feature.teacher.joincode

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ocula_app.core.common.AppError
import com.example.ocula_app.core.common.AppResult
import com.example.ocula_app.core.common.UiState
import com.example.ocula_app.domain.model.JoinCode
import com.example.ocula_app.domain.repository.TeacherSpaceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class TeacherJoinCodeViewModel(
    val spaceId: String,
    private val spaceRepository: TeacherSpaceRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<List<JoinCode>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<JoinCode>>> = _uiState.asStateFlow()

    private val _showOnceCode = MutableStateFlow<String?>(null)
    val showOnceCode: StateFlow<String?> = _showOnceCode.asStateFlow()

    private val _isCreating = MutableStateFlow(false)
    val isCreating: StateFlow<Boolean> = _isCreating.asStateFlow()

    private val _createError = MutableStateFlow<AppError?>(null)
    val createError: StateFlow<AppError?> = _createError.asStateFlow()

    private val _revokingCodeId = MutableStateFlow<String?>(null)
    val revokingCodeId: StateFlow<String?> = _revokingCodeId.asStateFlow()

    private val _currentCode = MutableStateFlow<String?>(null)
    val currentCode: StateFlow<String?> = _currentCode.asStateFlow()

    init {
        loadJoinCodes()
    }

    fun loadJoinCodes() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            when (val result = spaceRepository.getJoinCodes(spaceId)) {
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

    fun createJoinCode(maxUses: Int? = null, expiresAt: String? = null) {
        viewModelScope.launch {
            _isCreating.value = true
            _createError.value = null

            when (val result = spaceRepository.createJoinCode(spaceId, expiresAt = expiresAt, maxUses = maxUses)) {
                is AppResult.Success -> {
                    // Set show-once code in memory only!
                    _showOnceCode.value = result.value.code
                    _currentCode.value = result.value.code
                    loadJoinCodes()
                }
                is AppResult.Failure -> {
                    _createError.value = result.error
                }
            }
            _isCreating.value = false
        }
    }

    // Buat kode baru: buat kode aktif baru, lalu cabut kode aktif sebelumnya.
    fun regenerateCode() {
        viewModelScope.launch {
            _isCreating.value = true
            _createError.value = null
            val previousIds = (_uiState.value as? UiState.Content)?.value
                ?.filter { it.revokedAt == null }
                ?.map { it.id }
                .orEmpty()
            when (val result = spaceRepository.createJoinCode(spaceId)) {
                is AppResult.Success -> {
                    _currentCode.value = result.value.code
                    previousIds.forEach { spaceRepository.revokeJoinCode(spaceId, it) }
                    loadJoinCodes()
                }
                is AppResult.Failure -> {
                    _createError.value = result.error
                }
            }
            _isCreating.value = false
        }
    }

    fun dismissShowOnceCode() {
        _showOnceCode.value = null
    }

    fun revokeJoinCode(codeId: String) {
        viewModelScope.launch {
            _revokingCodeId.value = codeId
            when (val result = spaceRepository.revokeJoinCode(spaceId, codeId)) {
                is AppResult.Success -> {
                    loadJoinCodes()
                }
                is AppResult.Failure -> {
                    _createError.value = result.error
                }
            }
            _revokingCodeId.value = null
        }
    }

    class Factory(
        private val spaceId: String,
        private val repository: TeacherSpaceRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TeacherJoinCodeViewModel(spaceId, repository) as T
        }
    }
}
