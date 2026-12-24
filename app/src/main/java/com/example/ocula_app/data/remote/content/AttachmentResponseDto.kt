package com.example.ocula_app.data.remote.content

import com.example.ocula_app.domain.model.MaterialAttachment
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AttachmentResponseDto(
    val id: String,
    @SerialName("material_id") val materialId: String,
    @SerialName("file_name") val fileName: String,
    @SerialName("file_type") val fileType: String,
    @SerialName("size_bytes") val sizeBytes: Long,
    @SerialName("created_at") val createdAt: String,
)

fun AttachmentResponseDto.toDomain(): MaterialAttachment {
    return MaterialAttachment(
        id = id,
        materialId = materialId,
        fileName = fileName,
        fileType = fileType,
        sizeBytes = sizeBytes,
        createdAt = createdAt,
    )
}
