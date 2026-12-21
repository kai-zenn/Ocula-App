package com.example.ocula_app.domain.model

import java.math.BigDecimal

enum class QuizStatus {
    ACTIVE,
    ARCHIVED;

    companion object {
        fun fromString(raw: String?): QuizStatus? {
            return when (raw?.uppercase()) {
                "ACTIVE" -> ACTIVE
                "ARCHIVED" -> ARCHIVED
                else -> null
            }
        }
    }
}

enum class QuizVersionStatus {
    DRAFT,
    PUBLISHED,
    ARCHIVED;

    companion object {
        fun fromString(raw: String?): QuizVersionStatus? {
            return when (raw?.uppercase()) {
                "DRAFT" -> DRAFT
                "PUBLISHED" -> PUBLISHED
                "ARCHIVED" -> ARCHIVED
                else -> null
            }
        }
    }
}

data class Quiz(
    val id: String,
    val topicId: String,
    val title: String,
    val description: String?,
    val status: QuizStatus,
    val createdAt: String,
    val updatedAt: String,
)

data class QuizVersionSummary(
    val id: String,
    val quizId: String,
    val versionNumber: Int,
    val status: QuizVersionStatus,
    val instructions: String?,
    val maxAttempts: Int?,
    val publishedAt: String?,
    val createdAt: String,
    val updatedAt: String,
)

data class TeacherQuizDetail(
    val quiz: Quiz,
    val versions: List<QuizVersionSummary>,
)

data class TeacherQuizOptionInput(
    val contentText: String,
    val isCorrect: Boolean,
    val position: Int,
)

data class TeacherQuizOption(
    val id: String,
    val questionId: String,
    val contentText: String,
    val isCorrect: Boolean,
    val position: Int,
)

data class TeacherQuizQuestion(
    val id: String,
    val quizVersionId: String,
    val promptText: String,
    val questionType: String,
    val points: BigDecimal,
    val position: Int,
    val options: List<TeacherQuizOption>,
)

data class TeacherQuizVersion(
    val id: String,
    val quizId: String,
    val versionNumber: Int,
    val status: QuizVersionStatus,
    val instructions: String?,
    val maxAttempts: Int?,
    val publishedAt: String?,
    val questions: List<TeacherQuizQuestion>,
    val createdAt: String,
    val updatedAt: String,
)
