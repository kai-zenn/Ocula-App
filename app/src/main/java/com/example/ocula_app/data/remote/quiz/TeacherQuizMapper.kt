package com.example.ocula_app.data.remote.quiz

import com.example.ocula_app.domain.model.Quiz
import com.example.ocula_app.domain.model.QuizStatus
import com.example.ocula_app.domain.model.QuizVersionStatus
import com.example.ocula_app.domain.model.QuizVersionSummary
import com.example.ocula_app.domain.model.TeacherQuizDetail
import com.example.ocula_app.domain.model.TeacherQuizOption
import com.example.ocula_app.domain.model.TeacherQuizQuestion
import com.example.ocula_app.domain.model.TeacherQuizVersion
import kotlinx.serialization.json.JsonNull
import java.math.BigDecimal
import java.math.RoundingMode
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.put

fun JsonObject?.parseTextField(): String {
    val obj = this ?: return ""
    if (obj.isEmpty() || !obj.containsKey("text")) return ""
    val element = obj["text"] ?: return ""
    if (element is JsonNull) {
        throw IllegalArgumentException("Field 'text' cannot be JsonNull")
    }
    val primitive = element as? JsonPrimitive
        ?: throw IllegalArgumentException("Field 'text' must be a JSON primitive string")
    if (!primitive.isString) {
        throw IllegalArgumentException("Field 'text' must be a JSON string, got: $primitive")
    }
    return primitive.content
}

fun JsonObject?.parseMaxAttempts(): Int? {
    val obj = this ?: return null
    val element = obj["max_attempts"] ?: return null
    if (element is JsonNull) return null
    val primitive = element as? JsonPrimitive ?: return null
    if (primitive.isString) return null
    val intVal = primitive.intOrNull ?: return null
    return if (intVal > 0) intVal else null
}

fun parsePoints(pointsStr: String): BigDecimal {
    val bd = try {
        BigDecimal(pointsStr)
    } catch (e: Throwable) {
        throw IllegalArgumentException("Invalid points format: $pointsStr", e)
    }
    if (bd < BigDecimal.ZERO) {
        throw IllegalArgumentException("Points cannot be negative: $bd")
    }
    if (bd.scale() > 3) {
        throw IllegalArgumentException("Points cannot have more than 3 decimal places: $bd")
    }
    val intPartPrecision = bd.precision() - bd.scale()
    if (intPartPrecision > 9 && bd >= BigDecimal.TEN.pow(9)) {
        throw IllegalArgumentException("Integer part of points cannot exceed 999999999: $bd")
    }
    return bd.setScale(3, RoundingMode.UNNECESSARY)
}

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
    val mappedVersions = versions?.map { it.toSummaryDomain() } ?: emptyList()
    return TeacherQuizDetail(
        quiz = quiz,
        versions = mappedVersions,
    )
}

fun TeacherQuizVersionResponseDto.toSummaryDomain(): QuizVersionSummary {
    val statusEnum = QuizVersionStatus.fromString(status)
        ?: throw IllegalArgumentException("Unknown quiz version status: $status")
    val maxAttempts = settingsJson.parseMaxAttempts()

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
    val maxAttempts = settingsJson.parseMaxAttempts()
    val mappedQuestions = questions?.map { it.toDomain() } ?: emptyList()

    return TeacherQuizVersion(
        id = id,
        quizId = quizId,
        versionNumber = versionNumber,
        status = statusEnum,
        instructions = instructions,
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

    val parsedPrompt = promptJson.parseTextField()
    val parsedPoints = parsePoints(points)
    val mappedOptions = options?.map { it.toDomain() } ?: emptyList()

    return TeacherQuizQuestion(
        id = id,
        quizVersionId = quizVersionId,
        promptText = parsedPrompt,
        questionType = questionType,
        points = parsedPoints,
        position = position,
        options = mappedOptions,
    )
}

fun TeacherQuizOptionResponseDto.toDomain(): TeacherQuizOption {
    val parsedContent = contentJson.parseTextField()

    return TeacherQuizOption(
        id = id,
        questionId = questionId,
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
    if (this < BigDecimal.ZERO) {
        throw IllegalArgumentException("Points cannot be negative: $this")
    }
    if (this.scale() > 3) {
        throw IllegalArgumentException("Points cannot have more than 3 decimal places: $this")
    }
    val intPartPrecision = this.precision() - this.scale()
    if (intPartPrecision > 9 && this >= BigDecimal.TEN.pow(9)) {
        throw IllegalArgumentException("Integer part of points cannot exceed 999999999: $this")
    }
    return this.setScale(3, RoundingMode.UNNECESSARY).toPlainString()
}
