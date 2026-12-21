package com.example.ocula_app.domain.model

import java.math.BigDecimal

data class StudentQuizSummary(
    val id: String,
    val topicId: String,
    val title: String,
    val description: String?,
    val publishedVersionId: String,
    val versionNumber: Int,
)

data class StudentQuizOption(
    val id: String,
    val contentText: String,
    val position: Int,
)

data class StudentQuizQuestion(
    val id: String,
    val promptText: String,
    val questionType: String,
    val points: BigDecimal,
    val position: Int,
    val options: List<StudentQuizOption>,
)

data class StudentQuizVersion(
    val id: String,
    val quizId: String,
    val versionNumber: Int,
    val instructions: String?,
    val maxAttempts: Int?,
    val questions: List<StudentQuizQuestion>,
)

data class QuizAttemptResult(
    val id: String,
    val enrollmentId: String,
    val quizVersionId: String,
    val attemptNumber: Int,
    val clientAttemptId: String,
    val status: String,
    val score: BigDecimal?,
    val maxScore: BigDecimal?,
    val startedAt: String,
    val submittedAt: String?,
)

data class StartQuizAttemptRequest(
    val quizVersionId: String,
    val clientAttemptId: String,
)

data class SubmittedQuizAnswer(
    val questionId: String,
    val selectedOptionId: String,
)

data class SubmitQuizAttemptRequest(
    val answers: List<SubmittedQuizAnswer>,
)
