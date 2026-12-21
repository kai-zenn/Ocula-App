package com.example.ocula_app.data.repository

import com.example.ocula_app.core.common.AppError
import com.example.ocula_app.core.common.AppResult
import com.example.ocula_app.core.network.ApiErrorParser
import com.example.ocula_app.data.remote.quiz.CreateQuizOptionInlineDto
import com.example.ocula_app.data.remote.quiz.CreateQuizOptionRequestDto
import com.example.ocula_app.data.remote.quiz.CreateQuizQuestionRequestDto
import com.example.ocula_app.data.remote.quiz.CreateQuizRequestDto
import com.example.ocula_app.data.remote.quiz.CreateQuizVersionRequestDto
import com.example.ocula_app.data.remote.quiz.TeacherQuizApi
import com.example.ocula_app.data.remote.quiz.UpdateQuizOptionRequestDto
import com.example.ocula_app.data.remote.quiz.UpdateQuizQuestionRequestDto
import com.example.ocula_app.data.remote.quiz.UpdateQuizRequestDto
import com.example.ocula_app.data.remote.quiz.UpdateQuizVersionRequestDto
import com.example.ocula_app.data.remote.quiz.toDomain
import com.example.ocula_app.data.remote.quiz.toOptionJsonObject
import com.example.ocula_app.data.remote.quiz.toPointsString
import com.example.ocula_app.data.remote.quiz.toPromptJsonObject
import com.example.ocula_app.domain.model.Quiz
import com.example.ocula_app.domain.model.QuizStatus
import com.example.ocula_app.domain.model.TeacherQuizDetail
import com.example.ocula_app.domain.model.TeacherQuizOption
import com.example.ocula_app.domain.model.TeacherQuizQuestion
import com.example.ocula_app.domain.model.TeacherQuizVersion
import com.example.ocula_app.domain.repository.TeacherQuizRepository
import java.math.BigDecimal
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class TeacherQuizRepositoryImpl(
    private val quizApi: TeacherQuizApi,
    private val errorParser: ApiErrorParser,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : TeacherQuizRepository {

    override suspend fun getQuizzes(topicId: String): AppResult<List<Quiz>> = withContext(ioDispatcher) {
        val response = try {
            quizApi.getQuizzes(topicId)
        } catch (t: Throwable) {
            return@withContext AppResult.Failure(errorParser.fromThrowable(t))
        }

        if (!response.isSuccessful) {
            return@withContext AppResult.Failure(errorParser.fromResponse(response))
        }

        val dtos = response.body()?.data ?: emptyList()
        AppResult.Success(dtos.map { it.toDomain() })
    }

    override suspend fun createQuiz(
        topicId: String,
        title: String,
        description: String?,
    ): AppResult<Quiz> = withContext(ioDispatcher) {
        val response = try {
            quizApi.createQuiz(
                topicId = topicId,
                body = CreateQuizRequestDto(
                    title = title.trim(),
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

    override suspend fun getQuizDetail(quizId: String): AppResult<TeacherQuizDetail> = withContext(ioDispatcher) {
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

        AppResult.Success(dto.toDomain())
    }

    override suspend fun updateQuiz(
        quizId: String,
        title: String?,
        description: String?,
        status: QuizStatus?,
    ): AppResult<Quiz> = withContext(ioDispatcher) {
        val response = try {
            quizApi.updateQuiz(
                quizId = quizId,
                body = UpdateQuizRequestDto(
                    title = title?.trim(),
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

    override suspend fun createQuizVersion(
        quizId: String,
        instructions: String?,
        maxAttempts: Int?,
    ): AppResult<TeacherQuizVersion> = withContext(ioDispatcher) {
        val settingsObj = maxAttempts?.let { attempts ->
            buildJsonObject { put("max_attempts", attempts) }
        }

        val response = try {
            quizApi.createQuizVersion(
                quizId = quizId,
                body = CreateQuizVersionRequestDto(
                    instructions = instructions?.ifBlank { null },
                    settingsJson = settingsObj,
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

    override suspend fun getQuizVersion(versionId: String): AppResult<TeacherQuizVersion> = withContext(ioDispatcher) {
        val response = try {
            quizApi.getQuizVersion(versionId)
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

    override suspend fun updateQuizVersion(
        versionId: String,
        instructions: String?,
        maxAttempts: Int?,
    ): AppResult<TeacherQuizVersion> = withContext(ioDispatcher) {
        val settingsObj = maxAttempts?.let { attempts ->
            buildJsonObject { put("max_attempts", attempts) }
        }

        val response = try {
            quizApi.updateQuizVersion(
                versionId = versionId,
                body = UpdateQuizVersionRequestDto(
                    instructions = instructions,
                    settingsJson = settingsObj,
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

    override suspend fun publishQuizVersion(versionId: String): AppResult<TeacherQuizVersion> = withContext(ioDispatcher) {
        val response = try {
            quizApi.publishQuizVersion(versionId)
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

    override suspend fun createQuestion(
        versionId: String,
        promptText: String,
        points: BigDecimal,
        position: Int,
        options: List<TeacherQuizOption>,
    ): AppResult<TeacherQuizQuestion> = withContext(ioDispatcher) {
        val inlineOptions = if (options.isNotEmpty()) {
            options.mapIndexed { idx, opt ->
                CreateQuizOptionInlineDto(
                    contentJson = opt.contentText.toOptionJsonObject(),
                    isCorrect = opt.isCorrect,
                    position = if (opt.position > 0) opt.position else idx,
                )
            }
        } else null

        val response = try {
            quizApi.createQuestion(
                versionId = versionId,
                body = CreateQuizQuestionRequestDto(
                    promptJson = promptText.trim().toPromptJsonObject(),
                    points = points.toPointsString(),
                    position = position,
                    options = inlineOptions,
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

    override suspend fun updateQuestion(
        questionId: String,
        promptText: String?,
        points: BigDecimal?,
        position: Int?,
    ): AppResult<TeacherQuizQuestion> = withContext(ioDispatcher) {
        val response = try {
            quizApi.updateQuestion(
                questionId = questionId,
                body = UpdateQuizQuestionRequestDto(
                    promptJson = promptText?.trim()?.toPromptJsonObject(),
                    points = points?.toPointsString(),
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

    override suspend fun deleteQuestion(questionId: String): AppResult<Unit> = withContext(ioDispatcher) {
        val response = try {
            quizApi.deleteQuestion(questionId)
        } catch (t: Throwable) {
            return@withContext AppResult.Failure(errorParser.fromThrowable(t))
        }

        if (!response.isSuccessful) {
            return@withContext AppResult.Failure(errorParser.fromResponse(response))
        }

        AppResult.Success(Unit)
    }

    override suspend fun createOption(
        questionId: String,
        contentText: String,
        isCorrect: Boolean,
        position: Int,
    ): AppResult<TeacherQuizOption> = withContext(ioDispatcher) {
        val response = try {
            quizApi.createOption(
                questionId = questionId,
                body = CreateQuizOptionRequestDto(
                    contentJson = contentText.trim().toOptionJsonObject(),
                    isCorrect = isCorrect,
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

    override suspend fun updateOption(
        optionId: String,
        contentText: String?,
        isCorrect: Boolean?,
        position: Int?,
    ): AppResult<TeacherQuizOption> = withContext(ioDispatcher) {
        val response = try {
            quizApi.updateOption(
                optionId = optionId,
                body = UpdateQuizOptionRequestDto(
                    contentJson = contentText?.trim()?.toOptionJsonObject(),
                    isCorrect = isCorrect,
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

    override suspend fun deleteOption(optionId: String): AppResult<Unit> = withContext(ioDispatcher) {
        val response = try {
            quizApi.deleteOption(optionId)
        } catch (t: Throwable) {
            return@withContext AppResult.Failure(errorParser.fromThrowable(t))
        }

        if (!response.isSuccessful) {
            return@withContext AppResult.Failure(errorParser.fromResponse(response))
        }

        AppResult.Success(Unit)
    }
}
