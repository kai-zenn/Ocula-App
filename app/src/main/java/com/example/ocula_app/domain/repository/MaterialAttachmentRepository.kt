package com.example.ocula_app.domain.repository

import com.example.ocula_app.core.common.AppResult
import com.example.ocula_app.domain.model.MaterialAttachment
import java.io.File
import okhttp3.MultipartBody

interface MaterialAttachmentRepository {
    suspend fun getTeacherAttachments(materialId: String): AppResult<List<MaterialAttachment>>
    suspend fun uploadTeacherAttachment(materialId: String, filePart: MultipartBody.Part): AppResult<MaterialAttachment>
    suspend fun deleteTeacherAttachment(attachmentId: String): AppResult<Unit>
    suspend fun downloadTeacherAttachment(attachmentId: String, targetFile: File): AppResult<File>

    suspend fun getStudentAttachments(materialId: String): AppResult<List<MaterialAttachment>>
    suspend fun downloadStudentAttachment(attachmentId: String, targetFile: File): AppResult<File>
}
