package com.example.ocula_app.data.repository

import com.example.ocula_app.core.common.AppError
import com.example.ocula_app.core.common.AppResult
import com.example.ocula_app.core.network.ApiErrorParser
import com.example.ocula_app.data.remote.quiz.StartQuizAttemptRequestDto
import com.example.ocula_app.data.remote.quiz.StudentQuizApi
import com.example.ocula_app.data.remote.quiz.SubmitQuizAttemptRequestDto
import com.example.ocula_app.data.remote.quiz.SubmittedQuizAnswerDto
import com.example.ocula_app.data.remote.quiz.toDomain
import com.example.ocula_app.domain.model.QuizAttemptResult
import com.example.ocula_app.domain.model.StartQuizAttemptRequest
import com.example.ocula_app.domain.model.StudentQuizSummary
import com.example.ocula_app.domain.model.StudentQuizVersion
import com.example.ocula_app.domain.model.SubmitQuizAttemptRequest
import com.example.ocula_app.domain.model.SubmittedQuizAnswer
import com.example.ocula_app.domain.repository.StudentQuizRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class StudentQuizRepositoryImpl(
    private val quizApi: StudentQuizApi,
    private val errorParser: ApiErrorParser,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : StudentQuizRepository {

    override suspend fun getQuizzes(topicId: String): AppResult<List<StudentQuizSummary>> = withContext(ioDispatcher) {
        val response = try {
            quizApi.getQuizzes(topicId)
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

    override suspend fun getQuizDetail(quizId: String): AppResult<StudentQuizVersion> = withContext(ioDispatcher) {
        val response = try {
            quizApi.getQuizDetail(quizId)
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

    override suspend fun startAttempt(
        enrollmentId: String,
        quizVersionId: String,
        clientAttemptId: String,
    ): AppResult<QuizAttemptResult> = withContext(ioDispatcher) {
        val domainRequest = StartQuizAttemptRequest(quizVersionId = quizVersionId, clientAttemptId = clientAttemptId)
        val response = try {
            quizApi.startAttempt(
                enrollmentId,
                StartQuizAttemptRequestDto(
                    quizVersionId = domainRequest.quizVersionId,
                    clientAttemptId = domainRequest.clientAttemptId,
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

        val domain = try {
            dto.toDomain()
        } catch (_: IllegalArgumentException) {
            return@withContext AppResult.Failure(AppError.Unexpected)
        }

        AppResult.Success(domain)
    }

    override suspend fun submitAttempt(
        enrollmentId: String,
        attemptId: String,
        answers: List<SubmittedQuizAnswer>,
    ): AppResult<QuizAttemptResult> = withContext(ioDispatcher) {
        val domainRequest = SubmitQuizAttemptRequest(answers = answers)
        val response = try {
            quizApi.submitAttempt(
                enrollmentId,
                attemptId,
                SubmitQuizAttemptRequestDto(
                    answers = domainRequest.answers.map {
                        SubmittedQuizAnswerDto(
                            questionId = it.questionId,
                            selectedOptionId = it.selectedOptionId,
                        )
                    },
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

        val domain = try {
            dto.toDomain()
        } catch (_: IllegalArgumentException) {
            return@withContext AppResult.Failure(AppError.Unexpected)
        }

        AppResult.Success(domain)
    }

    override suspend fun getAttempts(enrollmentId: String): AppResult<List<QuizAttemptResult>> = withContext(ioDispatcher) {
        val response = try {
            quizApi.getAttempts(enrollmentId)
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

    override suspend fun getAttemptDetail(enrollmentId: String, attemptId: String): AppResult<QuizAttemptResult> = withContext(ioDispatcher) {
        val response = try {
            quizApi.getAttemptDetail(enrollmentId, attemptId)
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
