package com.example.ocula_app.feature.teacher.materials

import com.example.ocula_app.domain.model.PublicationStatus

data class TeacherMaterialEditorUiState(
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isPublishing: Boolean = false,
    val isArchiving: Boolean = false,
    val materialId: String? = null,
    val titleInput: String = "",
    val descInput: String = "",
    val contentTextInput: String = "",
    val publicationStatus: PublicationStatus = PublicationStatus.DRAFT,
    val titleError: String? = null,
    val errorMessage: String? = null,
    val saveSuccess: Boolean = false,
)

sealed interface TeacherMaterialEditorEffect {
    data object NavigateBack : TeacherMaterialEditorEffect
    data class ShowMessage(val message: String) : TeacherMaterialEditorEffect
}
