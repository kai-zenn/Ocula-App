package com.example.ocula_app.feature.student.result

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ocula_app.core.common.AppError
import com.example.ocula_app.core.common.AppResult
import com.example.ocula_app.domain.repository.StudentQuizRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class StudentQuizResultViewModel(
    val enrollmentId: String,
    val attemptId: String,
    private val studentQuizRepository: StudentQuizRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        StudentQuizResultUiState(
            enrollmentId = enrollmentId,
            attemptId = attemptId,
        )
    )
    val uiState: StateFlow<StudentQuizResultUiState> = _uiState.asStateFlow()

    private val _effects = Channel<StudentQuizResultEffect>(Channel.BUFFERED)
    val effects: Flow<StudentQuizResultEffect> = _effects.receiveAsFlow()

    init {
        loadAttemptDetail()
    }

    fun onRetryDetail() {
        loadAttemptDetail()
    }

    fun loadAttemptDetail() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoadingDetail = true,
                    detailError = null,
                )
            }

            when (val result = studentQuizRepository.getAttemptDetail(enrollmentId, attemptId)) {
                is AppResult.Failure -> {
                    _uiState.update {
                        it.copy(
                            isLoadingDetail = false,
                            detailError = formatError(result.error),
                        )
                    }
                }
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoadingDetail = false,
                            attemptResult = result.value,
                        )
                    }
                }
            }
        }
    }

    fun onLoadHistory() {
        if (_uiState.value.isLoadingHistory) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    showHistory = true,
                    isLoadingHistory = true,
                    historyError = null,
                )
            }

            when (val result = studentQuizRepository.getAttempts(enrollmentId)) {
                is AppResult.Failure -> {
                    _uiState.update {
                        it.copy(
                            isLoadingHistory = false,
                            historyError = formatError(result.error),
                        )
                    }
                }
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoadingHistory = false,
                            historyAttempts = result.value,
                        )
                    }
                }
            }
        }
    }

    fun onNavigateToSubjects() {
        viewModelScope.launch {
            _effects.send(StudentQuizResultEffect.NavigateToSubjects)
        }
    }

    private fun formatError(error: AppError): String {
        return when (error) {
            AppError.Network -> "Gagal terhubung ke jaringan. Periksa koneksi internet Anda."
            AppError.Timeout -> "Koneksi waktu habis. Silakan coba lagi."
            is AppError.Api -> {
                when (error.httpStatus) {
                    400 -> error.message.ifBlank { "Permintaan tidak valid (400)." }
                    404 -> error.message.ifBlank { "Data tidak ditemukan (404)." }
                    else -> error.message.ifBlank { "Terjadi kesalahan pada server (${error.httpStatus})." }
                }
            }
            AppError.Unexpected -> "Terjadi kesalahan sistem tidak terduga."
        }
    }

    class Factory(
        private val enrollmentId: String,
        private val attemptId: String,
        private val studentQuizRepository: StudentQuizRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return StudentQuizResultViewModel(
                enrollmentId = enrollmentId,
                attemptId = attemptId,
                studentQuizRepository = studentQuizRepository,
            ) as T
        }
    }
}
