package com.example.ocula_app.feature.teacher.materials

import com.example.ocula_app.domain.model.MaterialAttachment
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

    // Material Attachments
    val attachments: List<MaterialAttachment> = emptyList(),
    val isLoadingAttachments: Boolean = false,
    val isUploadingAttachment: Boolean = false,
    val deletingAttachmentId: String? = null,
    val downloadingAttachmentId: String? = null,
    val attachmentError: String? = null,
    val showPermissionConsentDialog: Boolean = false,
    val attachmentToDelete: MaterialAttachment? = null,
)

sealed interface TeacherMaterialEditorEffect {
    data object NavigateBack : TeacherMaterialEditorEffect
    data class ShowMessage(val message: String) : TeacherMaterialEditorEffect
    data object LaunchDocumentPicker : TeacherMaterialEditorEffect
}
