package com.example.ocula_app.feature.student.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ocula_app.core.common.AppError
import com.example.ocula_app.core.common.AppResult
import com.example.ocula_app.domain.model.StudentEnrollmentStatus
import com.example.ocula_app.domain.model.StudentLearningSpace
import com.example.ocula_app.domain.repository.StudentSpaceRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

class StudentHomeViewModel(
    private val studentSpaceRepository: StudentSpaceRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(StudentHomeUiState(isLoading = true))
    val uiState: StateFlow<StudentHomeUiState> = _uiState.asStateFlow()

    private val _effects = Channel<StudentHomeEffect>(Channel.BUFFERED)
    val effects: Flow<StudentHomeEffect> = _effects.receiveAsFlow()

    init {
        loadSpaces()
    }

    fun onRefresh() {
        loadSpaces()
    }

    fun loadSpaces() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            val spacesResult = studentSpaceRepository.getLearningSpaces()
            val enrollmentsResult = studentSpaceRepository.getEnrollments()

            if (spacesResult is AppResult.Success && enrollmentsResult is AppResult.Success) {
                val spacesMap = spacesResult.value.associateBy { idProvider(it) }
                val activeEnrollments = enrollmentsResult.value.filter { it.status == StudentEnrollmentStatus.ACTIVE }
                val pairedItems = activeEnrollments.mapNotNull { enrollment ->
                    val space = spacesMap[enrollment.learningSpaceId]
                    if (space != null) {
                        StudentSpaceItem(space = space, enrollment = enrollment)
                    } else {
                        null
                    }
                }
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    spacesWithEnrollment = pairedItems,
                    errorMessage = null,
                )
            } else {
                val error = when {
                    spacesResult is AppResult.Failure -> spacesResult.error
                    enrollmentsResult is AppResult.Failure -> enrollmentsResult.error
                    else -> AppError.Unexpected
                }
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = formatError(error),
                )
            }
        }
    }

    private fun idProvider(space: StudentLearningSpace): String = space.id

    fun onJoinCodeChanged(code: String) {
        _uiState.value = _uiState.value.copy(
            joinCodeInput = code,
            joinError = null,
        )
    }

    fun onJoinSubmit() {
        val rawCode = _uiState.value.joinCodeInput
        val trimmedCode = rawCode.trim().uppercase()

        if (trimmedCode.length != 6) {
            _uiState.value = _uiState.value.copy(
                joinError = "Kode ruang harus terdiri dari 6 karakter",
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isJoining = true, joinError = null)
            when (val result = studentSpaceRepository.joinLearningSpace(trimmedCode)) {
                is AppResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        joinCodeInput = "",
                        isJoining = false,
                        joinError = null,
                    )
                    _effects.send(StudentHomeEffect.ShowMessage("Berhasil bergabung ke ruang belajar"))
                    loadSpaces()
                }
                is AppResult.Failure -> {
                    _uiState.value = _uiState.value.copy(
                        isJoining = false,
                        joinError = formatError(result.error),
                    )
                }
            }
        }
    }

    fun onLeaveSpace(enrollmentId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(leavingEnrollmentId = enrollmentId, errorMessage = null)
            when (val result = studentSpaceRepository.leaveEnrollment(enrollmentId)) {
                is AppResult.Success -> {
                    _uiState.value = _uiState.value.copy(leavingEnrollmentId = null)
                    _effects.send(StudentHomeEffect.ShowMessage("Berhasil keluar dari ruang belajar"))
                    loadSpaces()
                }
                is AppResult.Failure -> {
                    _uiState.value = _uiState.value.copy(
                        leavingEnrollmentId = null,
                        errorMessage = formatError(result.error),
                    )
                }
            }
        }
    }

    fun onOpenSpace(spaceId: String, enrollmentId: String) {
        viewModelScope.launch {
            _effects.send(StudentHomeEffect.NavigateToSubjects(spaceId, enrollmentId))
        }
    }

    fun onDismissError() {
        _uiState.value = _uiState.value.copy(
            errorMessage = null,
            joinError = null,
        )
    }

    private fun formatError(error: AppError): String {
        return when (error) {
            AppError.Network -> "Gagal terhubung ke jaringan. Periksa koneksi internet Anda."
            AppError.Timeout -> "Koneksi waktu habis. Silakan coba lagi."
            is AppError.Api -> {
                when (error.httpStatus) {
                    400 -> error.message.ifBlank { "Permintaan tidak valid (400)." }
                    404 -> error.message.ifBlank { "Ruang belajar atau kode tidak ditemukan (404)." }
                    409 -> error.message.ifBlank { "Konflik: Anda sudah bergabung dengan ruang belajar ini (409)." }
                    else -> error.message.ifBlank { "Terjadi kesalahan pada server (${error.httpStatus})." }
                }
            }
            AppError.Unexpected -> "Terjadi kesalahan sistem tidak terduga."
        }
    }

    class Factory(
        private val studentSpaceRepository: StudentSpaceRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return StudentHomeViewModel(studentSpaceRepository) as T
        }
    }
}
