package com.example.ocula_app.data.repository

import com.example.ocula_app.core.common.AppError
import com.example.ocula_app.core.common.AppResult
import com.example.ocula_app.core.network.ApiErrorParser
import com.example.ocula_app.data.remote.content.StudentContentApi
import com.example.ocula_app.data.remote.content.toDomain
import com.example.ocula_app.domain.model.Material
import com.example.ocula_app.domain.model.Subject
import com.example.ocula_app.domain.model.Topic
import com.example.ocula_app.domain.repository.StudentContentRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class StudentContentRepositoryImpl(
    private val studentContentApi: StudentContentApi,
    private val errorParser: ApiErrorParser,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : StudentContentRepository {

    override suspend fun getSubjects(spaceId: String): AppResult<List<Subject>> = withContext(ioDispatcher) {
        val response = try {
            studentContentApi.getSubjects(spaceId)
        } catch (t: Throwable) {
            return@withContext AppResult.Failure(errorParser.fromThrowable(t))
        }

        if (!response.isSuccessful) {
            return@withContext AppResult.Failure(errorParser.fromResponse(response))
        }

        val dtos = response.body()?.data ?: return@withContext AppResult.Failure(AppError.Unexpected)
        val domainList = try {
            dtos.map { it.toDomain() }
        } catch (_: IllegalArgumentException) {
            return@withContext AppResult.Failure(AppError.Unexpected)
        }
        AppResult.Success(domainList)
    }

    override suspend fun getTopics(subjectId: String): AppResult<List<Topic>> = withContext(ioDispatcher) {
        val response = try {
            studentContentApi.getTopics(subjectId)
        } catch (t: Throwable) {
            return@withContext AppResult.Failure(errorParser.fromThrowable(t))
        }

        if (!response.isSuccessful) {
            return@withContext AppResult.Failure(errorParser.fromResponse(response))
        }

        val dtos = response.body()?.data ?: return@withContext AppResult.Failure(AppError.Unexpected)
        val domainList = try {
            dtos.map { it.toDomain() }
        } catch (_: IllegalArgumentException) {
            return@withContext AppResult.Failure(AppError.Unexpected)
        }
        AppResult.Success(domainList)
    }

    override suspend fun getMaterials(topicId: String): AppResult<List<Material>> = withContext(ioDispatcher) {
        val response = try {
            studentContentApi.getMaterials(topicId)
        } catch (t: Throwable) {
            return@withContext AppResult.Failure(errorParser.fromThrowable(t))
        }

        if (!response.isSuccessful) {
            return@withContext AppResult.Failure(errorParser.fromResponse(response))
        }

        val dtos = response.body()?.data ?: return@withContext AppResult.Failure(AppError.Unexpected)
        val domainList = try {
            dtos.map { it.toDomain() }
        } catch (_: IllegalArgumentException) {
            return@withContext AppResult.Failure(AppError.Unexpected)
        }
        AppResult.Success(domainList)
    }

    override suspend fun getMaterial(materialId: String): AppResult<Material> = withContext(ioDispatcher) {
        val response = try {
            studentContentApi.getMaterial(materialId)
        } catch (t: Throwable) {
            return@withContext AppResult.Failure(errorParser.fromThrowable(t))
        }

        if (!response.isSuccessful) {
            return@withContext AppResult.Failure(errorParser.fromResponse(response))
        }

        val dto = response.body()?.data
            ?: return@withContext AppResult.Failure(AppError.Unexpected)

        val domain = try {
            dto.toDomain()
        } catch (_: IllegalArgumentException) {
            return@withContext AppResult.Failure(AppError.Unexpected)
        }

        AppResult.Success(domain)
    }
}
