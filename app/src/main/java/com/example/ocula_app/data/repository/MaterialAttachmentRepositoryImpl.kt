package com.example.ocula_app.data.repository

import com.example.ocula_app.core.common.AppError
import com.example.ocula_app.core.common.AppResult
import com.example.ocula_app.core.network.ApiErrorParser
import com.example.ocula_app.data.remote.content.MaterialAttachmentApi
import com.example.ocula_app.data.remote.content.toDomain
import com.example.ocula_app.domain.model.MaterialAttachment
import com.example.ocula_app.domain.repository.MaterialAttachmentRepository
import java.io.File
import java.io.FileOutputStream
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MultipartBody
import okhttp3.ResponseBody

class MaterialAttachmentRepositoryImpl(
    private val attachmentApi: MaterialAttachmentApi,
    private val errorParser: ApiErrorParser,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : MaterialAttachmentRepository {

    override suspend fun getTeacherAttachments(materialId: String): AppResult<List<MaterialAttachment>> = withContext(ioDispatcher) {
        val response = try {
            attachmentApi.getTeacherAttachments(materialId)
        } catch (t: Throwable) {
            return@withContext AppResult.Failure(errorParser.fromThrowable(t))
        }

        if (!response.isSuccessful) {
            return@withContext AppResult.Failure(errorParser.fromResponse(response))
        }

        val dtos = response.body()?.data ?: emptyList()
        AppResult.Success(dtos.map { it.toDomain() })
    }

    override suspend fun uploadTeacherAttachment(
        materialId: String,
        filePart: MultipartBody.Part,
    ): AppResult<MaterialAttachment> = withContext(ioDispatcher) {
        val response = try {
            attachmentApi.uploadTeacherAttachment(materialId, filePart)
        } catch (t: Throwable) {
            return@withContext AppResult.Failure(errorParser.fromThrowable(t))
        }

        if (!response.isSuccessful) {
            return@withContext AppResult.Failure(errorParser.fromResponse(response))
        }

        val dto = response.body()?.data ?: return@withContext AppResult.Failure(AppError.Unexpected)
        AppResult.Success(dto.toDomain())
    }

    override suspend fun deleteTeacherAttachment(attachmentId: String): AppResult<Unit> = withContext(ioDispatcher) {
        val response = try {
            attachmentApi.deleteTeacherAttachment(attachmentId)
        } catch (t: Throwable) {
            return@withContext AppResult.Failure(errorParser.fromThrowable(t))
        }

        if (!response.isSuccessful) {
            return@withContext AppResult.Failure(errorParser.fromResponse(response))
        }

        AppResult.Success(Unit)
    }

    override suspend fun downloadTeacherAttachment(
        attachmentId: String,
        targetFile: File,
    ): AppResult<File> = withContext(ioDispatcher) {
        val response = try {
            attachmentApi.downloadTeacherAttachment(attachmentId)
        } catch (t: Throwable) {
            return@withContext AppResult.Failure(errorParser.fromThrowable(t))
        }

        if (!response.isSuccessful) {
            return@withContext AppResult.Failure(errorParser.fromResponse(response))
        }

        val body: ResponseBody = response.body() ?: return@withContext AppResult.Failure(AppError.Unexpected)
        saveResponseBodyToFile(body, targetFile)
    }

    override suspend fun getStudentAttachments(materialId: String): AppResult<List<MaterialAttachment>> = withContext(ioDispatcher) {
        val response = try {
            attachmentApi.getStudentAttachments(materialId)
        } catch (t: Throwable) {
            return@withContext AppResult.Failure(errorParser.fromThrowable(t))
        }

        if (!response.isSuccessful) {
            return@withContext AppResult.Failure(errorParser.fromResponse(response))
        }

        val dtos = response.body()?.data ?: emptyList()
        AppResult.Success(dtos.map { it.toDomain() })
    }

    override suspend fun downloadStudentAttachment(
        attachmentId: String,
        targetFile: File,
    ): AppResult<File> = withContext(ioDispatcher) {
        val response = try {
            attachmentApi.downloadStudentAttachment(attachmentId)
        } catch (t: Throwable) {
            return@withContext AppResult.Failure(errorParser.fromThrowable(t))
        }

        if (!response.isSuccessful) {
            return@withContext AppResult.Failure(errorParser.fromResponse(response))
        }

        val body: ResponseBody = response.body() ?: return@withContext AppResult.Failure(AppError.Unexpected)
        saveResponseBodyToFile(body, targetFile)
    }

    private fun saveResponseBodyToFile(body: ResponseBody, targetFile: File): AppResult<File> {
        return try {
            targetFile.parentFile?.mkdirs()
            body.byteStream().use { input ->
                FileOutputStream(targetFile).use { output ->
                    input.copyTo(output)
                }
            }
            AppResult.Success(targetFile)
        } catch (e: Exception) {
            AppResult.Failure(errorParser.fromThrowable(e))
        }
    }
}
