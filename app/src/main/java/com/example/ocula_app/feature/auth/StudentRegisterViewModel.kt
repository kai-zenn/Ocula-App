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

class StudentRegisterViewModel(
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _displayName = MutableStateFlow("")
    val displayName: StateFlow<String> = _displayName.asStateFlow()

    private val _studentCode = MutableStateFlow("")
    val studentCode: StateFlow<String> = _studentCode.asStateFlow()

    private val _pin = MutableStateFlow("")
    val pin: StateFlow<String> = _pin.asStateFlow()

    private val _displayNameError = MutableStateFlow<String?>(null)
    val displayNameError: StateFlow<String?> = _displayNameError.asStateFlow()

    private val _studentCodeError = MutableStateFlow<String?>(null)
    val studentCodeError: StateFlow<String?> = _studentCodeError.asStateFlow()

    private val _pinError = MutableStateFlow<String?>(null)
    val pinError: StateFlow<String?> = _pinError.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<AppError?>(null)
    val error: StateFlow<AppError?> = _error.asStateFlow()

    fun onDisplayNameChanged(value: String) {
        _displayName.value = value
        validateDisplayName(value)
    }

    fun onStudentCodeChanged(value: String) {
        val uppercase = value.uppercase().take(40)
        _studentCode.value = uppercase
        validateStudentCode(uppercase)
    }

    fun onPinChanged(value: String) {
        val digitsOnly = value.filter { it.isDigit() }.take(8)
        _pin.value = digitsOnly
        validatePin(digitsOnly)
    }

    fun appendPinDigit(digit: Char) {
        if (_pin.value.length < 8 && digit.isDigit()) {
            val updated = _pin.value + digit
            _pin.value = updated
            validatePin(updated)
        }
    }

    fun backspacePin() {
        if (_pin.value.isNotEmpty()) {
            val updated = _pin.value.dropLast(1)
            _pin.value = updated
            validatePin(updated)
        }
    }

    fun clearPin() {
        _pin.value = ""
        validatePin("")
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

    private fun validateStudentCode(value: String): Boolean {
        val trimmed = value.trim()
        return when {
            trimmed.isBlank() -> {
                _studentCodeError.value = "Kode Siswa wajib diisi"
                false
            }
            trimmed.length > 40 -> {
                _studentCodeError.value = "Kode Siswa maksimal 40 karakter"
                false
            }
            else -> {
                _studentCodeError.value = null
                true
            }
        }
    }

    private fun validatePin(value: String): Boolean {
        return when {
            value.length < 4 || value.length > 8 -> {
                _pinError.value = "PIN harus berisi 4 hingga 8 angka"
                false
            }
            else -> {
                _pinError.value = null
                true
            }
        }
    }

    fun register() {
        val validName = validateDisplayName(_displayName.value)
        val validCode = validateStudentCode(_studentCode.value)
        val validPin = validatePin(_pin.value)

        if (!validName || !validCode || !validPin) return

        val trimmedName = _displayName.value.trim()
        val trimmedCode = _studentCode.value.trim().uppercase()
        val rawPin = _pin.value

        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            when (val result = authRepository.registerStudent(trimmedName, trimmedCode, rawPin)) {
                is AppResult.Success -> {
                    // Auto login -> SessionState di AuthRepository akan memicu navigasi otomatis via SessionGate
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
            return StudentRegisterViewModel(repository) as T
        }
    }
}
