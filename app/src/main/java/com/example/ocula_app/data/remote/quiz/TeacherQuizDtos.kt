package com.example.ocula_app.data.remote.quiz

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

@Serializable
data class CreateQuizRequestDto(
    val title: String,
    val description: String? = null,
)

@Serializable
data class UpdateQuizRequestDto(
    val title: String? = null,
    val description: String? = null,
    val status: String? = null,
)

@Serializable
data class QuizResponseDto(
    val id: String,
    @SerialName("topic_id") val topicId: String,
    val title: String,
    val description: String? = null,
    val status: String,
    @SerialName("created_at") val createdAt: String,
    @SerialName("updated_at") val updatedAt: String,
)

@Serializable
data class TeacherQuizDetailResponseDto(
    val id: String,
    @SerialName("topic_id") val topicId: String,
    val title: String,
    val description: String? = null,
    val status: String,
    @SerialName("created_at") val createdAt: String,
    @SerialName("updated_at") val updatedAt: String,
    val versions: List<TeacherQuizVersionResponseDto> = emptyList(),
)

@Serializable
data class CreateQuizVersionRequestDto(
    val instructions: String? = null,
    @SerialName("settings_json") val settingsJson: JsonObject? = null,
)

@Serializable
data class UpdateQuizVersionRequestDto(
    val instructions: String? = null,
    @SerialName("settings_json") val settingsJson: JsonObject? = null,
)

@Serializable
data class TeacherQuizVersionResponseDto(
    val id: String,
    @SerialName("quiz_id") val quizId: String,
    @SerialName("version_number") val versionNumber: Int,
    val status: String,
    val instructions: String? = null,
    @SerialName("settings_json") val settingsJson: JsonObject? = null,
    @SerialName("published_at") val publishedAt: String? = null,
    val questions: List<TeacherQuizQuestionResponseDto>? = null,
    @SerialName("created_at") val createdAt: String,
    @SerialName("updated_at") val updatedAt: String,
)

@Serializable
data class CreateQuizOptionInlineDto(
    @SerialName("content_json") val contentJson: JsonObject,
    @SerialName("is_correct") val isCorrect: Boolean,
    val position: Int = 0,
)

@Serializable
data class CreateQuizQuestionRequestDto(
    @SerialName("prompt_json") val promptJson: JsonObject,
    @SerialName("question_type") val questionType: String = "MULTIPLE_CHOICE",
    val points: String = "1.000",
    val position: Int = 0,
    val options: List<CreateQuizOptionInlineDto>? = null,
)

@Serializable
data class UpdateQuizQuestionRequestDto(
    @SerialName("prompt_json") val promptJson: JsonObject? = null,
    val points: String? = null,
    val position: Int? = null,
)

@Serializable
data class TeacherQuizQuestionResponseDto(
    val id: String,
    @SerialName("quiz_version_id") val quizVersionId: String,
    @SerialName("prompt_json") val promptJson: JsonObject? = null,
    @SerialName("question_type") val questionType: String,
    val points: String = "1.000",
    val position: Int = 0,
    val options: List<TeacherQuizOptionResponseDto>? = null,
    @SerialName("created_at") val createdAt: String,
    @SerialName("updated_at") val updatedAt: String,
)

@Serializable
data class CreateQuizOptionRequestDto(
    @SerialName("content_json") val contentJson: JsonObject,
    @SerialName("is_correct") val isCorrect: Boolean,
    val position: Int = 0,
)

@Serializable
data class UpdateQuizOptionRequestDto(
    @SerialName("content_json") val contentJson: JsonObject? = null,
    @SerialName("is_correct") val isCorrect: Boolean? = null,
    val position: Int? = null,
)

@Serializable
data class TeacherQuizOptionResponseDto(
    val id: String,
    @SerialName("question_id") val questionId: String,
    @SerialName("content_json") val contentJson: JsonObject? = null,
    @SerialName("is_correct") val isCorrect: Boolean,
    val position: Int = 0,
    @SerialName("created_at") val createdAt: String,
    @SerialName("updated_at") val updatedAt: String,
)
