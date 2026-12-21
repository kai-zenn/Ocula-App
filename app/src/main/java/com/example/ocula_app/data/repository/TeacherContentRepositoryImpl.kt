package com.example.ocula_app.data.repository

import com.example.ocula_app.core.common.AppError
import com.example.ocula_app.core.common.AppResult
import com.example.ocula_app.core.network.ApiErrorParser
import com.example.ocula_app.data.remote.content.CreateMaterialRequestDto
import com.example.ocula_app.data.remote.content.CreateSubjectRequestDto
import com.example.ocula_app.data.remote.content.CreateTopicRequestDto
import com.example.ocula_app.data.remote.content.TeacherContentApi
import com.example.ocula_app.data.remote.content.UpdateMaterialRequestDto
import com.example.ocula_app.data.remote.content.UpdateSubjectRequestDto
import com.example.ocula_app.data.remote.content.UpdateTopicRequestDto
import com.example.ocula_app.data.remote.content.toDomain
import com.example.ocula_app.domain.model.ContentStatus
import com.example.ocula_app.domain.model.Material
import com.example.ocula_app.domain.model.PublicationStatus
import com.example.ocula_app.domain.model.Subject
import com.example.ocula_app.domain.model.Topic
import com.example.ocula_app.domain.repository.TeacherContentRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonObject

class TeacherContentRepositoryImpl(
    private val contentApi: TeacherContentApi,
    private val errorParser: ApiErrorParser,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : TeacherContentRepository {

    override suspend fun getSubjects(spaceId: String): AppResult<List<Subject>> = withContext(ioDispatcher) {
        val response = try {
            contentApi.getSubjects(spaceId)
        } catch (t: Throwable) {
            return@withContext AppResult.Failure(errorParser.fromThrowable(t))
        }

        if (!response.isSuccessful) {
            return@withContext AppResult.Failure(errorParser.fromResponse(response))
        }

        val dtos = response.body()?.data ?: emptyList()
        AppResult.Success(dtos.map { it.toDomain() })
    }

    override suspend fun createSubject(
        spaceId: String,
        title: String,
        description: String?,
        position: Int,
    ): AppResult<Subject> = withContext(ioDispatcher) {
        val response = try {
            contentApi.createSubject(
                spaceId = spaceId,
                body = CreateSubjectRequestDto(
                    title = title.trim(),
                    description = description?.ifBlank { null },
                    position = position,
                ),
            )
        } catch (t: Throwable) {
            return@withContext AppResult.Failure(errorParser.fromThrowable(t))
        }

        if (!response.isSuccessful) {
            return@withContext AppResult.Failure(errorParser.fromResponse(response))
        }

        val dto = response.body()?.data
            ?: return@withContext AppResult.Failure(AppError.Unexpected)

        AppResult.Success(dto.toDomain())
    }

    override suspend fun updateSubject(
        subjectId: String,
        title: String?,
        description: String?,
        position: Int?,
        status: ContentStatus?,
    ): AppResult<Subject> = withContext(ioDispatcher) {
        val response = try {
            contentApi.updateSubject(
                subjectId = subjectId,
                body = UpdateSubjectRequestDto(
                    title = title?.trim(),
                    description = description,
                    position = position,
                    status = status?.name,
                ),
            )
        } catch (t: Throwable) {
            return@withContext AppResult.Failure(errorParser.fromThrowable(t))
        }

        if (!response.isSuccessful) {
            return@withContext AppResult.Failure(errorParser.fromResponse(response))
        }

        val dto = response.body()?.data
            ?: return@withContext AppResult.Failure(AppError.Unexpected)

        AppResult.Success(dto.toDomain())
    }

    override suspend fun getTopics(subjectId: String): AppResult<List<Topic>> = withContext(ioDispatcher) {
        val response = try {
            contentApi.getTopics(subjectId)
        } catch (t: Throwable) {
            return@withContext AppResult.Failure(errorParser.fromThrowable(t))
        }

        if (!response.isSuccessful) {
            return@withContext AppResult.Failure(errorParser.fromResponse(response))
        }

        val dtos = response.body()?.data ?: emptyList()
        AppResult.Success(dtos.map { it.toDomain() })
    }

    override suspend fun createTopic(
        subjectId: String,
        title: String,
        description: String?,
        position: Int,
    ): AppResult<Topic> = withContext(ioDispatcher) {
        val response = try {
            contentApi.createTopic(
                subjectId = subjectId,
                body = CreateTopicRequestDto(
                    title = title.trim(),
                    description = description?.ifBlank { null },
                    position = position,
                ),
            )
        } catch (t: Throwable) {
            return@withContext AppResult.Failure(errorParser.fromThrowable(t))
        }

        if (!response.isSuccessful) {
            return@withContext AppResult.Failure(errorParser.fromResponse(response))
        }

        val dto = response.body()?.data
            ?: return@withContext AppResult.Failure(AppError.Unexpected)

        AppResult.Success(dto.toDomain())
    }

    override suspend fun updateTopic(
        topicId: String,
        title: String?,
        description: String?,
        position: Int?,
        status: ContentStatus?,
    ): AppResult<Topic> = withContext(ioDispatcher) {
        val response = try {
            contentApi.updateTopic(
                topicId = topicId,
                body = UpdateTopicRequestDto(
                    title = title?.trim(),
                    description = description,
                    position = position,
                    status = status?.name,
                ),
            )
        } catch (t: Throwable) {
            return@withContext AppResult.Failure(errorParser.fromThrowable(t))
        }

        if (!response.isSuccessful) {
            return@withContext AppResult.Failure(errorParser.fromResponse(response))
        }

        val dto = response.body()?.data
            ?: return@withContext AppResult.Failure(AppError.Unexpected)

        AppResult.Success(dto.toDomain())
    }

    override suspend fun getMaterials(topicId: String): AppResult<List<Material>> = withContext(ioDispatcher) {
        val response = try {
            contentApi.getMaterials(topicId)
        } catch (t: Throwable) {
            return@withContext AppResult.Failure(errorParser.fromThrowable(t))
        }

        if (!response.isSuccessful) {
            return@withContext AppResult.Failure(errorParser.fromResponse(response))
        }

        val dtos = response.body()?.data ?: emptyList()
        AppResult.Success(dtos.map { it.toDomain() })
    }

    override suspend fun getMaterial(materialId: String): AppResult<Material> = withContext(ioDispatcher) {
        val response = try {
            contentApi.getMaterial(materialId)
        } catch (t: Throwable) {
            return@withContext AppResult.Failure(errorParser.fromThrowable(t))
        }

        if (!response.isSuccessful) {
            return@withContext AppResult.Failure(errorParser.fromResponse(response))
        }

        val dto = response.body()?.data
            ?: return@withContext AppResult.Failure(AppError.Unexpected)

        AppResult.Success(dto.toDomain())
    }

    override suspend fun createMaterial(
        topicId: String,
        title: String,
        description: String?,
        contentJson: JsonObject?,
        position: Int,
    ): AppResult<Material> = withContext(ioDispatcher) {
        val response = try {
            contentApi.createMaterial(
                topicId = topicId,
                body = CreateMaterialRequestDto(
                    title = title.trim(),
                    description = description?.ifBlank { null },
                    contentJson = contentJson,
                    position = position,
                ),
            )
        } catch (t: Throwable) {
            return@withContext AppResult.Failure(errorParser.fromThrowable(t))
        }

        if (!response.isSuccessful) {
            return@withContext AppResult.Failure(errorParser.fromResponse(response))
        }

        val dto = response.body()?.data
            ?: return@withContext AppResult.Failure(AppError.Unexpected)

        AppResult.Success(dto.toDomain())
    }

    override suspend fun updateMaterial(
        materialId: String,
        title: String?,
        description: String?,
        contentJson: JsonObject?,
        position: Int?,
        publicationStatus: PublicationStatus?,
    ): AppResult<Material> = withContext(ioDispatcher) {
        val response = try {
            contentApi.updateMaterial(
                materialId = materialId,
                body = UpdateMaterialRequestDto(
                    title = title?.trim(),
                    description = description,
                    contentJson = contentJson,
                    position = position,
                    publicationStatus = publicationStatus?.name,
                ),
            )
        } catch (t: Throwable) {
            return@withContext AppResult.Failure(errorParser.fromThrowable(t))
        }

        if (!response.isSuccessful) {
            return@withContext AppResult.Failure(errorParser.fromResponse(response))
        }

        val dto = response.body()?.data
            ?: return@withContext AppResult.Failure(AppError.Unexpected)

        AppResult.Success(dto.toDomain())
    }

    override suspend fun publishMaterial(materialId: String): AppResult<Material> = withContext(ioDispatcher) {
        val response = try {
            contentApi.publishMaterial(materialId)
        } catch (t: Throwable) {
            return@withContext AppResult.Failure(errorParser.fromThrowable(t))
        }

        if (!response.isSuccessful) {
            return@withContext AppResult.Failure(errorParser.fromResponse(response))
        }

        val dto = response.body()?.data
            ?: return@withContext AppResult.Failure(AppError.Unexpected)

        AppResult.Success(dto.toDomain())
    }
}
