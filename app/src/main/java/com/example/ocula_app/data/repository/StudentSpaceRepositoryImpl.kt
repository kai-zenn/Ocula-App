package com.example.ocula_app.data.repository

import com.example.ocula_app.core.common.AppError
import com.example.ocula_app.core.common.AppResult
import com.example.ocula_app.core.network.ApiErrorParser
import com.example.ocula_app.data.remote.space.JoinLearningSpaceRequestDto
import com.example.ocula_app.data.remote.space.StudentSpaceApi
import com.example.ocula_app.data.remote.space.toDomain
import com.example.ocula_app.domain.model.StudentEnrollment
import com.example.ocula_app.domain.model.StudentLearningSpace
import com.example.ocula_app.domain.repository.StudentSpaceRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class StudentSpaceRepositoryImpl(
    private val studentSpaceApi: StudentSpaceApi,
    private val errorParser: ApiErrorParser,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : StudentSpaceRepository {

    override suspend fun getLearningSpaces(): AppResult<List<StudentLearningSpace>> = withContext(ioDispatcher) {
        val response = try {
            studentSpaceApi.getLearningSpaces()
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

    override suspend fun joinLearningSpace(code: String): AppResult<StudentEnrollment> = withContext(ioDispatcher) {
        val trimmedCode = code.trim().uppercase()
        val response = try {
            studentSpaceApi.joinLearningSpace(
                JoinLearningSpaceRequestDto(code = trimmedCode),
            )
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

    override suspend fun getEnrollments(): AppResult<List<StudentEnrollment>> = withContext(ioDispatcher) {
        val response = try {
            studentSpaceApi.getEnrollments()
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

    override suspend fun leaveEnrollment(enrollmentId: String): AppResult<StudentEnrollment> = withContext(ioDispatcher) {
        val response = try {
            studentSpaceApi.leaveEnrollment(enrollmentId)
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
