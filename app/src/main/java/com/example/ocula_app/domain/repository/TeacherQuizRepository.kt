package com.example.ocula_app.domain.repository

import com.example.ocula_app.core.common.AppResult
import com.example.ocula_app.domain.model.Quiz
import com.example.ocula_app.domain.model.QuizStatus
import com.example.ocula_app.domain.model.TeacherQuizDetail
import com.example.ocula_app.domain.model.TeacherQuizOption
import com.example.ocula_app.domain.model.TeacherQuizOptionInput
import com.example.ocula_app.domain.model.TeacherQuizQuestion
import com.example.ocula_app.domain.model.TeacherQuizVersion
import java.math.BigDecimal

interface TeacherQuizRepository {
    suspend fun getQuizzes(topicId: String): AppResult<List<Quiz>>
    suspend fun createQuiz(
        topicId: String,
        title: String,
        description: String? = null,
    ): AppResult<Quiz>
    suspend fun getQuizDetail(quizId: String): AppResult<TeacherQuizDetail>
    suspend fun updateQuiz(
        quizId: String,
        title: String? = null,
        description: String? = null,
        status: QuizStatus? = null,
    ): AppResult<Quiz>

    suspend fun createQuizVersion(
        quizId: String,
        instructions: String? = null,
        maxAttempts: Int? = null,
    ): AppResult<TeacherQuizVersion>
    suspend fun getQuizVersion(versionId: String): AppResult<TeacherQuizVersion>
    suspend fun updateQuizVersion(
        versionId: String,
        instructions: String? = null,
        maxAttempts: Int? = null,
    ): AppResult<TeacherQuizVersion>
    suspend fun publishQuizVersion(versionId: String): AppResult<TeacherQuizVersion>

    suspend fun createQuestion(
        versionId: String,
        promptText: String,
        points: BigDecimal = BigDecimal("1.000"),
        position: Int = 0,
        options: List<TeacherQuizOptionInput> = emptyList(),
    ): AppResult<TeacherQuizQuestion>
    suspend fun updateQuestion(
        questionId: String,
        promptText: String? = null,
        points: BigDecimal? = null,
        position: Int? = null,
    ): AppResult<TeacherQuizQuestion>
    suspend fun deleteQuestion(questionId: String): AppResult<Unit>

    suspend fun createOption(
        questionId: String,
        contentText: String,
        isCorrect: Boolean,
        position: Int = 0,
    ): AppResult<TeacherQuizOption>
    suspend fun updateOption(
        optionId: String,
        contentText: String? = null,
        isCorrect: Boolean? = null,
        position: Int? = null,
    ): AppResult<TeacherQuizOption>
    suspend fun deleteOption(optionId: String): AppResult<Unit>
}
