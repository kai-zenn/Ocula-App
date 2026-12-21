package com.example.ocula_app.data.remote.quiz

import com.example.ocula_app.domain.model.QuizAttemptResult
import com.example.ocula_app.domain.model.StudentQuizOption
import com.example.ocula_app.domain.model.StudentQuizQuestion
import com.example.ocula_app.domain.model.StudentQuizSummary
import com.example.ocula_app.domain.model.StudentQuizVersion
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.intOrNull
import java.math.BigDecimal
import java.math.RoundingMode

fun JsonObject?.parseStudentTextField(): String {
    val obj = this ?: throw IllegalArgumentException("JSON object cannot be null")
    if (obj.isEmpty() || !obj.containsKey("text")) {
        throw IllegalArgumentException("JSON object missing 'text' field")
    }
    val element = obj["text"] ?: throw IllegalArgumentException("Field 'text' cannot be null")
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

fun JsonObject?.parseStudentMaxAttempts(): Int? {
    val obj = this ?: return null
    val element = obj["max_attempts"] ?: return null
    if (element is JsonNull) return null
    val primitive = element as? JsonPrimitive ?: return null
    if (primitive.isString) return null
    val intVal = primitive.intOrNull ?: return null
    return if (intVal > 0) intVal else null
}

fun parseStudentPoints(pointsStr: String): BigDecimal {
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
    return bd.setScale(3, RoundingMode.UNNECESSARY)
}

fun StudentQuizSummaryDto.toDomain(): StudentQuizSummary {
    if (id.isBlank() || topicId.isBlank() || publishedVersionId.isBlank()) {
        throw IllegalArgumentException("Missing required ID fields in StudentQuizSummaryDto")
    }
    return StudentQuizSummary(
        id = id,
        topicId = topicId,
        title = title,
        description = description,
        publishedVersionId = publishedVersionId,
        versionNumber = versionNumber,
    )
}

fun StudentQuizVersionDto.toDomain(): StudentQuizVersion {
    if (id.isBlank() || quizId.isBlank()) {
        throw IllegalArgumentException("Missing required ID fields in StudentQuizVersionDto")
    }
    val maxAttempts = settingsJson.parseStudentMaxAttempts()
    val mappedQuestions = questions.map { it.toDomain() }

    return StudentQuizVersion(
        id = id,
        quizId = quizId,
        versionNumber = versionNumber,
        instructions = instructions,
        maxAttempts = maxAttempts,
        questions = mappedQuestions,
    )
}

fun StudentQuizQuestionDto.toDomain(): StudentQuizQuestion {
    if (id.isBlank()) {
        throw IllegalArgumentException("Missing required ID field in StudentQuizQuestionDto")
    }
    if (questionType.uppercase() != "MULTIPLE_CHOICE") {
        throw IllegalArgumentException("Unsupported question type: $questionType")
    }

    val parsedPrompt = promptJson.parseStudentTextField()
    val parsedPoints = parseStudentPoints(points)
    val mappedOptions = options.map { it.toDomain() }

    return StudentQuizQuestion(
        id = id,
        promptText = parsedPrompt,
        questionType = questionType,
        points = parsedPoints,
        position = position,
        options = mappedOptions,
    )
}

fun StudentQuizOptionDto.toDomain(): StudentQuizOption {
    if (id.isBlank()) {
        throw IllegalArgumentException("Missing required ID field in StudentQuizOptionDto")
    }
    val parsedContent = contentJson.parseStudentTextField()

    return StudentQuizOption(
        id = id,
        contentText = parsedContent,
        position = position,
    )
}

fun QuizAttemptResultDto.toDomain(): QuizAttemptResult {
    if (id.isBlank() || enrollmentId.isBlank() || quizVersionId.isBlank()) {
        throw IllegalArgumentException("Missing required ID fields in QuizAttemptResultDto")
    }
    val parsedScore = score?.let { parseStudentPoints(it) }
    val parsedMaxScore = maxScore?.let { parseStudentPoints(it) }
    return QuizAttemptResult(
        id = id,
        enrollmentId = enrollmentId,
        quizVersionId = quizVersionId,
        attemptNumber = attemptNumber,
        clientAttemptId = clientAttemptId,
        status = status,
        score = parsedScore,
        maxScore = parsedMaxScore,
        startedAt = startedAt,
        submittedAt = submittedAt,
    )
}
