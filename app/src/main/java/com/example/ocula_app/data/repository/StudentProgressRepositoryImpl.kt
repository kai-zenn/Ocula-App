package com.example.ocula_app.data.repository

import com.example.ocula_app.core.common.AppError
import com.example.ocula_app.core.common.AppResult
import com.example.ocula_app.core.network.ApiErrorParser
import com.example.ocula_app.data.remote.progress.StudentProgressApi
import com.example.ocula_app.data.remote.progress.UpdateMaterialProgressRequestDto
import com.example.ocula_app.data.remote.progress.toDomain
import com.example.ocula_app.domain.model.MaterialProgress
import com.example.ocula_app.domain.model.MaterialProgressStatus
import com.example.ocula_app.domain.model.StudentLearningProgress
import com.example.ocula_app.domain.model.UpdateMaterialProgressRequest
import com.example.ocula_app.domain.repository.StudentProgressRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class StudentProgressRepositoryImpl(
    private val progressApi: StudentProgressApi,
    private val errorParser: ApiErrorParser,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : StudentProgressRepository {

    override suspend fun getLearningProgress(enrollmentId: String): AppResult<StudentLearningProgress> = withContext(ioDispatcher) {
        val response = try {
            progressApi.getLearningProgress(enrollmentId)
        } catch (t: Throwable) {
            return@withContext AppResult.Failure(errorParser.fromThrowable(t))
        }

        if (!response.isSuccessful) {
            return@withContext AppResult.Failure(errorParser.fromResponse(response))
        }

        val dto = response.body()?.data ?: return@withContext AppResult.Failure(AppError.Unexpected)
        val domain = try {
            dto.toDomain()
        } catch (_: IllegalArgumentException) {
            return@withContext AppResult.Failure(AppError.Unexpected)
        }
        AppResult.Success(domain)
    }

    override suspend fun updateMaterialProgress(
        enrollmentId: String,
        materialId: String,
        status: MaterialProgressStatus,
        accessedAt: String?,
    ): AppResult<MaterialProgress> = withContext(ioDispatcher) {
        val request = UpdateMaterialProgressRequest(status = status, accessedAt = accessedAt)
        val response = try {
            progressApi.updateMaterialProgress(
                enrollmentId = enrollmentId,
                materialId = materialId,
                body = UpdateMaterialProgressRequestDto(
                    status = request.status.name,
                    accessedAt = request.accessedAt,
                ),
            )
        } catch (t: Throwable) {
            return@withContext AppResult.Failure(errorParser.fromThrowable(t))
        }

        if (!response.isSuccessful) {
            return@withContext AppResult.Failure(errorParser.fromResponse(response))
        }

        val dto = response.body()?.data ?: return@withContext AppResult.Failure(AppError.Unexpected)
        val domain = try {
            dto.toDomain()
        } catch (_: IllegalArgumentException) {
            return@withContext AppResult.Failure(AppError.Unexpected)
        }
        AppResult.Success(domain)
    }

    override suspend fun getMaterialProgress(enrollmentId: String, materialId: String): AppResult<MaterialProgress> = withContext(ioDispatcher) {
        val response = try {
            progressApi.getMaterialProgress(enrollmentId, materialId)
        } catch (t: Throwable) {
            return@withContext AppResult.Failure(errorParser.fromThrowable(t))
        }

        if (!response.isSuccessful) {
            return@withContext AppResult.Failure(errorParser.fromResponse(response))
        }

        val dto = response.body()?.data ?: return@withContext AppResult.Failure(AppError.Unexpected)
        val domain = try {
            dto.toDomain()
        } catch (_: IllegalArgumentException) {
            return@withContext AppResult.Failure(AppError.Unexpected)
        }
        AppResult.Success(domain)
    }
}
