package com.example.ocula_app.feature.teacher.materials

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ocula_app.core.common.AppResult
import com.example.ocula_app.data.remote.content.toJsonObject
import com.example.ocula_app.domain.model.MaterialBlock
import com.example.ocula_app.domain.model.MaterialContent
import com.example.ocula_app.domain.model.PublicationStatus
import com.example.ocula_app.domain.repository.TeacherContentRepository
import com.example.ocula_app.feature.teacher.common.formatContentError
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TeacherMaterialEditorViewModel(
    val topicId: String,
    val materialId: String?,
    private val contentRepository: TeacherContentRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(TeacherMaterialEditorUiState(materialId = materialId))
    val uiState: StateFlow<TeacherMaterialEditorUiState> = _uiState.asStateFlow()

    private val _effects = Channel<TeacherMaterialEditorEffect>(Channel.BUFFERED)
    val effects: Flow<TeacherMaterialEditorEffect> = _effects.receiveAsFlow()

    init {
        if (!materialId.isNullOrBlank()) {
            loadMaterial(materialId)
        }
    }

    fun loadMaterial(id: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = contentRepository.getMaterial(id)) {
                is AppResult.Success -> {
                    val mat = result.value
                    val extractedText = mat.content.blocks.filterIsInstance<MaterialBlock.TextBlock>()
                        .joinToString("\n") { it.text }

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            materialId = mat.id,
                            titleInput = mat.title,
                            descInput = mat.description.orEmpty(),
                            contentTextInput = extractedText,
                            publicationStatus = mat.publicationStatus,
                        )
                    }
                }
                is AppResult.Failure -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = formatContentError(result.error),
                        )
                    }
                }
            }
        }
    }

    fun onTitleChanged(value: String) {
        val trimmed = value.trim()
        val err = when {
            trimmed.isBlank() -> "Judul materi tidak boleh kosong"
            trimmed.length > 160 -> "Judul materi maksimal 160 karakter"
            else -> null
        }
        _uiState.update {
            it.copy(
                titleInput = value,
                titleError = err,
                errorMessage = null,
            )
        }
    }

    fun onDescChanged(value: String) {
        _uiState.update { it.copy(descInput = value, errorMessage = null) }
    }

    fun onContentTextChanged(value: String) {
        _uiState.update { it.copy(contentTextInput = value, errorMessage = null) }
    }

    fun saveMaterial() {
        val currentState = _uiState.value
        if (currentState.isSaving || currentState.isPublishing || currentState.isArchiving) return
        if (currentState.publicationStatus != PublicationStatus.DRAFT) {
            _uiState.update { it.copy(errorMessage = "Hanya materi berstatus DRAFT yang dapat diubah.") }
            return
        }

        val title = currentState.titleInput.trim()
        if (title.isBlank() || title.length > 160) {
            _uiState.update { it.copy(titleError = "Judul materi wajib diisi (maks. 160 karakter)") }
            return
        }

        val contentObj = MaterialContent(
            blocks = if (currentState.contentTextInput.isNotBlank()) {
                listOf(MaterialBlock.TextBlock(currentState.contentTextInput.trim()))
            } else emptyList(),
        ).toJsonObject()

        val currentMatId = currentState.materialId

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            val result = if (currentMatId.isNullOrBlank()) {
                contentRepository.createMaterial(
                    topicId = topicId,
                    title = title,
                    description = currentState.descInput.ifBlank { null },
                    contentJson = contentObj,
                )
            } else {
                contentRepository.updateMaterial(
                    materialId = currentMatId,
                    title = title,
                    description = currentState.descInput.trim(),
                    contentJson = contentObj,
                )
            }
            _uiState.update { it.copy(isSaving = false) }

            when (result) {
                is AppResult.Success -> {
                    val saved = result.value
                    _uiState.update {
                        it.copy(
                            saveSuccess = true,
                            materialId = saved.id,
                            publicationStatus = saved.publicationStatus,
                        )
                    }
                    _effects.send(TeacherMaterialEditorEffect.ShowMessage("Materi berhasil disimpan"))
                }
                is AppResult.Failure -> {
                    _uiState.update { it.copy(errorMessage = formatContentError(result.error)) }
                }
            }
        }
    }

    fun publishMaterial() {
        val id = _uiState.value.materialId ?: return
        val currentState = _uiState.value
        if (currentState.isSaving || currentState.isPublishing || currentState.isArchiving) return

        viewModelScope.launch {
            _uiState.update { it.copy(isPublishing = true, errorMessage = null) }
            when (val result = contentRepository.publishMaterial(id)) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isPublishing = false,
                            publicationStatus = PublicationStatus.PUBLISHED,
                        )
                    }
                    _effects.send(TeacherMaterialEditorEffect.ShowMessage("Materi berhasil dipublikasikan"))
                }
                is AppResult.Failure -> {
                    _uiState.update {
                        it.copy(
                            isPublishing = false,
                            errorMessage = formatContentError(result.error),
                        )
                    }
                }
            }
        }
    }

    fun archiveMaterial() {
        val id = _uiState.value.materialId ?: return
        val currentState = _uiState.value
        if (currentState.isSaving || currentState.isPublishing || currentState.isArchiving) return

        viewModelScope.launch {
            _uiState.update { it.copy(isArchiving = true, errorMessage = null) }
            val result = contentRepository.updateMaterial(
                materialId = id,
                title = null,
                description = null,
                contentJson = null,
                publicationStatus = PublicationStatus.ARCHIVED,
            )
            _uiState.update { it.copy(isArchiving = false) }

            when (result) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(
                            publicationStatus = PublicationStatus.ARCHIVED,
                        )
                    }
                    _effects.send(TeacherMaterialEditorEffect.ShowMessage("Materi berhasil diarsipkan"))
                }
                is AppResult.Failure -> {
                    _uiState.update { it.copy(errorMessage = formatContentError(result.error)) }
                }
            }
        }
    }

    fun onBackClick() {
        viewModelScope.launch {
            _effects.send(TeacherMaterialEditorEffect.NavigateBack)
        }
    }

    class Factory(
        private val topicId: String,
        private val materialId: String?,
        private val repository: TeacherContentRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TeacherMaterialEditorViewModel(topicId, materialId, repository) as T
        }
    }
}
