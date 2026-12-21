package com.example.ocula_app.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ocula_app.core.common.AppError
import com.example.ocula_app.core.common.AppResult
import com.example.ocula_app.domain.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class TeacherRegisterViewModel(
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _displayName = MutableStateFlow("")
    val displayName: StateFlow<String> = _displayName.asStateFlow()

    private val _email = MutableStateFlow("")
    val email: StateFlow<String> = _email.asStateFlow()

    private val _password = MutableStateFlow("")
    val password: StateFlow<String> = _password.asStateFlow()

    private val _displayNameError = MutableStateFlow<String?>(null)
    val displayNameError: StateFlow<String?> = _displayNameError.asStateFlow()

    private val _emailError = MutableStateFlow<String?>(null)
    val emailError: StateFlow<String?> = _emailError.asStateFlow()

    private val _passwordError = MutableStateFlow<String?>(null)
    val passwordError: StateFlow<String?> = _passwordError.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<AppError?>(null)
    val error: StateFlow<AppError?> = _error.asStateFlow()

    fun onDisplayNameChanged(value: String) {
        _displayName.value = value
        validateDisplayName(value)
    }

    fun onEmailChanged(value: String) {
        _email.value = value
        validateEmail(value)
    }

    fun onPasswordChanged(value: String) {
        _password.value = value
        validatePassword(value)
    }

    private fun validateDisplayName(value: String): Boolean {
        val trimmed = value.trim()
        return when {
            trimmed.isBlank() -> {
                _displayNameError.value = "Nama tampilan wajib diisi"
                false
            }
            trimmed.length > 120 -> {
                _displayNameError.value = "Nama tampilan maksimal 120 karakter"
                false
            }
            else -> {
                _displayNameError.value = null
                true
            }
        }
    }

    private fun validateEmail(value: String): Boolean {
        val trimmed = value.trim()
        return when {
            trimmed.isBlank() -> {
                _emailError.value = "Email wajib diisi"
                false
            }
            trimmed.length > 254 -> {
                _emailError.value = "Email maksimal 254 karakter"
                false
            }
            !trimmed.contains("@") -> {
                _emailError.value = "Format email tidak valid"
                false
            }
            else -> {
                _emailError.value = null
                true
            }
        }
    }

    private fun validatePassword(value: String): Boolean {
        return when {
            value.length < 8 -> {
                _passwordError.value = "Password minimal 8 karakter"
                false
            }
            value.length > 128 -> {
                _passwordError.value = "Password maksimal 128 karakter"
                false
            }
            else -> {
                _passwordError.value = null
                true
            }
        }
    }

    fun register() {
        val validName = validateDisplayName(_displayName.value)
        val validEmail = validateEmail(_email.value)
        val validPass = validatePassword(_password.value)

        if (!validName || !validEmail || !validPass) return

        val trimmedName = _displayName.value.trim()
        val trimmedEmail = _email.value.trim().lowercase()
        val rawPassword = _password.value

        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            when (val result = authRepository.registerTeacher(trimmedName, trimmedEmail, rawPassword)) {
                is AppResult.Success -> {
                    // Berhasil register & auto-login -> SessionState di AuthRepository akan memicu navigasi otomatis via SessionGate
                }
                is AppResult.Failure -> {
                    _error.value = result.error
                }
            }
            _isLoading.value = false
        }
    }

    class Factory(
        private val repository: AuthRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TeacherRegisterViewModel(repository) as T
        }
    }
}
