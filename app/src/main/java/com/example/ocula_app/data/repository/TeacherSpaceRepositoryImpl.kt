package com.example.ocula_app.data.repository

import com.example.ocula_app.core.common.AppError
import com.example.ocula_app.core.common.AppResult
import com.example.ocula_app.core.network.ApiErrorParser
import com.example.ocula_app.data.remote.space.CreateJoinCodeRequestDto
import com.example.ocula_app.data.remote.space.CreateLearningSpaceRequestDto
import com.example.ocula_app.data.remote.space.TeacherSpaceApi
import com.example.ocula_app.data.remote.space.UpdateLearningSpaceRequestDto
import com.example.ocula_app.data.remote.space.toDomain
import com.example.ocula_app.domain.model.Enrollment
import com.example.ocula_app.domain.model.JoinCode
import com.example.ocula_app.domain.model.LearningSpace
import com.example.ocula_app.domain.model.LearningSpaceStudent
import com.example.ocula_app.domain.model.SpaceStatus
import com.example.ocula_app.domain.repository.TeacherSpaceRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class TeacherSpaceRepositoryImpl(
    private val spaceApi: TeacherSpaceApi,
    private val errorParser: ApiErrorParser,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : TeacherSpaceRepository {

    override suspend fun getLearningSpaces(): AppResult<List<LearningSpace>> = withContext(ioDispatcher) {
        val response = try {
            spaceApi.getLearningSpaces()
        } catch (t: Throwable) {
            return@withContext AppResult.Failure(errorParser.fromThrowable(t))
        }

        if (!response.isSuccessful) {
            return@withContext AppResult.Failure(errorParser.fromResponse(response))
        }

        val dtos = response.body()?.data ?: emptyList()
        AppResult.Success(dtos.map { it.toDomain() })
    }

    override suspend fun getLearningSpace(id: String): AppResult<LearningSpace> = withContext(ioDispatcher) {
        val response = try {
            spaceApi.getLearningSpace(id)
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

    override suspend fun createLearningSpace(
        name: String,
        description: String?,
    ): AppResult<LearningSpace> = withContext(ioDispatcher) {
        val response = try {
            spaceApi.createLearningSpace(
                CreateLearningSpaceRequestDto(
                    name = name.trim(),
                    description = description?.ifBlank { null },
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

    override suspend fun updateLearningSpace(
        id: String,
        name: String?,
        description: String?,
        status: SpaceStatus?,
    ): AppResult<LearningSpace> = withContext(ioDispatcher) {
        val response = try {
            spaceApi.updateLearningSpace(
                id = id,
                body = UpdateLearningSpaceRequestDto(
                    name = name?.trim(),
                    description = description,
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

    override suspend fun getJoinCodes(spaceId: String): AppResult<List<JoinCode>> = withContext(ioDispatcher) {
        val response = try {
            spaceApi.getJoinCodes(spaceId)
        } catch (t: Throwable) {
            return@withContext AppResult.Failure(errorParser.fromThrowable(t))
        }

        if (!response.isSuccessful) {
            return@withContext AppResult.Failure(errorParser.fromResponse(response))
        }

        val dtos = response.body()?.data ?: emptyList()
        AppResult.Success(dtos.map { it.toDomain() })
    }

    override suspend fun createJoinCode(
        spaceId: String,
        expiresAt: String?,
        maxUses: Int?,
    ): AppResult<JoinCode> = withContext(ioDispatcher) {
        val response = try {
            spaceApi.createJoinCode(
                spaceId = spaceId,
                body = CreateJoinCodeRequestDto(
                    expiresAt = expiresAt,
                    maxUses = maxUses,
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

    override suspend fun revokeJoinCode(
        spaceId: String,
        codeId: String,
    ): AppResult<Unit> = withContext(ioDispatcher) {
        val response = try {
            spaceApi.revokeJoinCode(spaceId = spaceId, codeId = codeId)
        } catch (t: Throwable) {
            return@withContext AppResult.Failure(errorParser.fromThrowable(t))
        }

        if (!response.isSuccessful) {
            return@withContext AppResult.Failure(errorParser.fromResponse(response))
        }

        AppResult.Success(Unit)
    }

    override suspend fun getStudents(spaceId: String): AppResult<List<LearningSpaceStudent>> = withContext(ioDispatcher) {
        val response = try {
            spaceApi.getEnrollments(spaceId)
        } catch (t: Throwable) {
            return@withContext AppResult.Failure(errorParser.fromThrowable(t))
        }

        if (!response.isSuccessful) {
            return@withContext AppResult.Failure(errorParser.fromResponse(response))
        }

        val dtos = response.body()?.data ?: emptyList()
        AppResult.Success(dtos.map { it.toDomain() })
    }

    override suspend fun removeStudent(enrollmentId: String): AppResult<Enrollment> = withContext(ioDispatcher) {
        val response = try {
            spaceApi.removeEnrollment(enrollmentId)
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
