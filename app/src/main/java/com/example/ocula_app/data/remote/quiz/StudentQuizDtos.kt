package com.example.ocula_app.data.remote.quiz

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

@Serializable
data class StudentQuizSummaryDto(
    val id: String,
    @SerialName("topic_id") val topicId: String,
    val title: String,
    val description: String? = null,
    @SerialName("published_version_id") val publishedVersionId: String,
    @SerialName("version_number") val versionNumber: Int,
)

@Serializable
data class StudentQuizVersionDto(
    val id: String,
    @SerialName("quiz_id") val quizId: String,
    @SerialName("version_number") val versionNumber: Int,
    val instructions: String? = null,
    @SerialName("settings_json") val settingsJson: JsonObject,
    val questions: List<StudentQuizQuestionDto>,
)

@Serializable
data class StudentQuizQuestionDto(
    val id: String,
    @SerialName("prompt_json") val promptJson: JsonObject,
    @SerialName("question_type") val questionType: String,
    val points: String,
    val position: Int,
    val options: List<StudentQuizOptionDto>,
)

@Serializable
data class StudentQuizOptionDto(
    val id: String,
    @SerialName("content_json") val contentJson: JsonObject,
    val position: Int,
)

@Serializable
data class QuizAttemptResultDto(
    val id: String,
    @SerialName("enrollment_id") val enrollmentId: String,
    @SerialName("quiz_version_id") val quizVersionId: String,
    @SerialName("attempt_number") val attemptNumber: Int,
    @SerialName("client_attempt_id") val clientAttemptId: String,
    val status: String,
    val score: String? = null,
    @SerialName("max_score") val maxScore: String? = null,
    @SerialName("started_at") val startedAt: String,
    @SerialName("submitted_at") val submittedAt: String? = null,
)

@Serializable
data class StartQuizAttemptRequestDto(
    @SerialName("quiz_version_id") val quizVersionId: String,
    @SerialName("client_attempt_id") val clientAttemptId: String,
)

@Serializable
data class SubmittedQuizAnswerDto(
    @SerialName("question_id") val questionId: String,
    @SerialName("selected_option_id") val selectedOptionId: String,
)

@Serializable
data class SubmitQuizAttemptRequestDto(
    val answers: List<SubmittedQuizAnswerDto>,
)
