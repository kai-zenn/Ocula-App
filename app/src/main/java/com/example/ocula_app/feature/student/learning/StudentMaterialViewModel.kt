package com.example.ocula_app.feature.student.learning

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ocula_app.core.common.AppError
import com.example.ocula_app.core.common.AppResult
import com.example.ocula_app.domain.model.MaterialProgressStatus
import com.example.ocula_app.domain.repository.StudentContentRepository
import com.example.ocula_app.domain.repository.StudentProgressRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class StudentMaterialViewModel(
    val enrollmentId: String,
    val materialId: String,
    private val studentContentRepository: StudentContentRepository,
    private val studentProgressRepository: StudentProgressRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        StudentMaterialUiState(
            enrollmentId = enrollmentId,
            materialId = materialId,
        )
    )
    val uiState: StateFlow<StudentMaterialUiState> = _uiState.asStateFlow()

    private val _effects = Channel<StudentMaterialEffect>(Channel.BUFFERED)
    val effects: Flow<StudentMaterialEffect> = _effects.receiveAsFlow()

    init {
        loadMaterial()
    }

    fun onRetry() {
        loadMaterial()
    }

    fun loadMaterial() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoadingMaterial = true,
                    errorMessage = null,
                    updateProgressError = null,
                )
            }

            when (val materialResult = studentContentRepository.getMaterial(materialId)) {
                is AppResult.Failure -> {
                    _uiState.update {
                        it.copy(
                            isLoadingMaterial = false,
                            errorMessage = formatError(materialResult.error),
                        )
                    }
                }
                is AppResult.Success -> {
                    val material = materialResult.value
                    val progressResult = studentProgressRepository.getMaterialProgress(
                        enrollmentId = enrollmentId,
                        materialId = materialId,
                    )

                    var status: MaterialProgressStatus? = null
                    var hasChanged = _uiState.value.progressChanged

                    if (progressResult is AppResult.Success) {
                        status = progressResult.value.status
                    }

                    if (status == null) {
                        when (val updateResult = studentProgressRepository.updateMaterialProgress(
                            enrollmentId = enrollmentId,
                            materialId = materialId,
                            status = MaterialProgressStatus.IN_PROGRESS,
                            accessedAt = null,
                        )) {
                            is AppResult.Success -> {
                                status = updateResult.value.status
                                hasChanged = true
                            }
                            is AppResult.Failure -> {
                                // Kegagalan mencatat IN_PROGRESS tidak boleh memblokir tampilan teks materi.
                                status = MaterialProgressStatus.IN_PROGRESS
                            }
                        }
                    }

                    _uiState.update {
                        it.copy(
                            isLoadingMaterial = false,
                            material = material,
                            progressStatus = status,
                            progressChanged = hasChanged,
                        )
                    }
                }
            }
        }
    }

    fun onMarkCompleted() {
        if (_uiState.value.isUpdatingProgress || _uiState.value.progressStatus == MaterialProgressStatus.COMPLETED) {
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isUpdatingProgress = true,
                    updateProgressError = null,
                )
            }

            when (val result = studentProgressRepository.updateMaterialProgress(
                enrollmentId = enrollmentId,
                materialId = materialId,
                status = MaterialProgressStatus.COMPLETED,
                accessedAt = null,
            )) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isUpdatingProgress = false,
                            progressStatus = result.value.status,
                            progressChanged = true,
                        )
                    }
                }
                is AppResult.Failure -> {
                    _uiState.update {
                        it.copy(
                            isUpdatingProgress = false,
                            updateProgressError = formatError(result.error),
                        )
                    }
                }
            }
        }
    }

    fun onBack() {
        viewModelScope.launch {
            _effects.send(StudentMaterialEffect.NavigateBack)
        }
    }

    fun onDismissUpdateProgressError() {
        _uiState.update {
            it.copy(updateProgressError = null)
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
        private val materialId: String,
        private val studentContentRepository: StudentContentRepository,
        private val studentProgressRepository: StudentProgressRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return StudentMaterialViewModel(
                enrollmentId = enrollmentId,
                materialId = materialId,
                studentContentRepository = studentContentRepository,
                studentProgressRepository = studentProgressRepository,
            ) as T
        }
    }
}
