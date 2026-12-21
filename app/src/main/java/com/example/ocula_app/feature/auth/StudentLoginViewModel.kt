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

class StudentLoginViewModel(
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _studentCode = MutableStateFlow("")
    val studentCode: StateFlow<String> = _studentCode.asStateFlow()

    private val _pin = MutableStateFlow("")
    val pin: StateFlow<String> = _pin.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<AppError?>(null)
    val error: StateFlow<AppError?> = _error.asStateFlow()

    fun onStudentCodeChanged(value: String) {
        val uppercase = value.uppercase().take(40)
        _studentCode.value = uppercase
        _error.value = null
    }

    fun onPinChanged(value: String) {
        val digitsOnly = value.filter { it.isDigit() }.take(32)
        _pin.value = digitsOnly
        _error.value = null
    }

    fun appendPinDigit(digit: Char) {
        if (_pin.value.length < 32 && digit.isDigit()) {
            _pin.value += digit
            _error.value = null
        }
    }

    fun backspacePin() {
        if (_pin.value.isNotEmpty()) {
            _pin.value = _pin.value.dropLast(1)
            _error.value = null
        }
    }

    fun clearPin() {
        _pin.value = ""
        _error.value = null
    }

    fun login() {
        if (_isLoading.value) return

        val trimmedCode = _studentCode.value.trim().uppercase()
        val rawPin = _pin.value

        if (trimmedCode.isBlank() || rawPin.isBlank()) {
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            when (val result = authRepository.loginStudent(trimmedCode, rawPin)) {
                is AppResult.Success -> {
                    // Berhasil login -> SessionState di AuthRepository akan memicu navigasi otomatis via SessionGate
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
            return StudentLoginViewModel(repository) as T
        }
    }
}
