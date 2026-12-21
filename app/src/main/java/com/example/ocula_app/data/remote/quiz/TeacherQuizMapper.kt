package com.example.ocula_app.data.remote.quiz

import com.example.ocula_app.domain.model.Quiz
import com.example.ocula_app.domain.model.QuizStatus
import com.example.ocula_app.domain.model.QuizVersionStatus
import com.example.ocula_app.domain.model.QuizVersionSummary
import com.example.ocula_app.domain.model.TeacherQuizDetail
import com.example.ocula_app.domain.model.TeacherQuizOption
import com.example.ocula_app.domain.model.TeacherQuizQuestion
import com.example.ocula_app.domain.model.TeacherQuizVersion
import java.math.BigDecimal
import java.math.RoundingMode
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put

fun QuizResponseDto.toDomain(): Quiz {
    val statusEnum = QuizStatus.fromString(status)
        ?: throw IllegalArgumentException("Unknown quiz status: $status")
    return Quiz(
        id = id,
        topicId = topicId,
        title = title,
        description = description,
        status = statusEnum,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )
}

fun TeacherQuizDetailResponseDto.toDomain(): TeacherQuizDetail {
    val statusEnum = QuizStatus.fromString(status)
        ?: throw IllegalArgumentException("Unknown quiz status: $status")
    val quiz = Quiz(
        id = id,
        topicId = topicId,
        title = title,
        description = description,
        status = statusEnum,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )
    val mappedVersions = versions.map { it.toSummaryDomain() }
    return TeacherQuizDetail(
        quiz = quiz,
        versions = mappedVersions,
    )
}

fun TeacherQuizVersionResponseDto.toSummaryDomain(): QuizVersionSummary {
    val statusEnum = QuizVersionStatus.fromString(status)
        ?: throw IllegalArgumentException("Unknown quiz version status: $status")
    val maxAttempts = runCatching {
        settingsJson?.get("max_attempts")?.jsonPrimitive?.intOrNull
    }.getOrNull()

    return QuizVersionSummary(
        id = id,
        quizId = quizId,
        versionNumber = versionNumber,
        status = statusEnum,
        instructions = instructions,
        maxAttempts = maxAttempts,
        publishedAt = publishedAt,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )
}

fun TeacherQuizVersionResponseDto.toDomain(): TeacherQuizVersion {
    val statusEnum = QuizVersionStatus.fromString(status)
        ?: throw IllegalArgumentException("Unknown quiz version status: $status")
    val maxAttempts = runCatching {
        settingsJson?.get("max_attempts")?.jsonPrimitive?.intOrNull
    }.getOrNull()
    val mappedQuestions = questions?.map { it.toDomain() } ?: emptyList()

    return TeacherQuizVersion(
        id = id,
        quizId = quizId,
        versionNumber = versionNumber,
        status = statusEnum,
        instructions = instructions,
        settingsJson = settingsJson,
        maxAttempts = maxAttempts,
        publishedAt = publishedAt,
        questions = mappedQuestions,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )
}

fun TeacherQuizQuestionResponseDto.toDomain(): TeacherQuizQuestion {
    if (questionType.uppercase() != "MULTIPLE_CHOICE") {
        throw IllegalArgumentException("Unsupported question type: $questionType")
    }

    val parsedPrompt = runCatching {
        promptJson?.get("text")?.jsonPrimitive?.content.orEmpty()
    }.getOrDefault("")

    val parsedPoints = runCatching {
        BigDecimal(points).setScale(3, RoundingMode.HALF_UP)
    }.getOrDefault(BigDecimal("1.000"))

    val mappedOptions = options?.map { it.toDomain() } ?: emptyList()

    return TeacherQuizQuestion(
        id = id,
        quizVersionId = quizVersionId,
        promptJson = promptJson,
        promptText = parsedPrompt,
        questionType = questionType,
        points = parsedPoints,
        position = position,
        options = mappedOptions,
    )
}

fun TeacherQuizOptionResponseDto.toDomain(): TeacherQuizOption {
    val parsedContent = runCatching {
        contentJson?.get("text")?.jsonPrimitive?.content.orEmpty()
    }.getOrDefault("")

    return TeacherQuizOption(
        id = id,
        questionId = questionId,
        contentJson = contentJson,
        contentText = parsedContent,
        isCorrect = isCorrect,
        position = position,
    )
}

fun String.toPromptJsonObject(): JsonObject {
    return buildJsonObject {
        put("text", this@toPromptJsonObject)
    }
}

fun String.toOptionJsonObject(): JsonObject {
    return buildJsonObject {
        put("text", this@toOptionJsonObject)
    }
}

fun BigDecimal.toPointsString(): String {
    return this.setScale(3, RoundingMode.HALF_UP).toPlainString()
}
