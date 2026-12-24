package com.example.ocula_app.feature.student.learning

import com.example.ocula_app.domain.model.Material
import com.example.ocula_app.domain.model.MaterialAttachment
import com.example.ocula_app.domain.model.MaterialProgressStatus

data class StudentMaterialUiState(
    val enrollmentId: String = "",
    val materialId: String = "",
    val isLoadingMaterial: Boolean = false,
    val isUpdatingProgress: Boolean = false,
    val material: Material? = null,
    val progressStatus: MaterialProgressStatus? = null,
    val errorMessage: String? = null,
    val updateProgressError: String? = null,
    val progressChanged: Boolean = false,

    // Material Attachments
    val attachments: List<MaterialAttachment> = emptyList(),
    val isLoadingAttachments: Boolean = false,
    val downloadingAttachmentId: String? = null,
    val attachmentError: String? = null,
)

sealed interface StudentMaterialEffect {
    data object NavigateBack : StudentMaterialEffect
}
