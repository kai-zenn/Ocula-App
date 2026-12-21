package com.example.ocula_app.data.remote.progress

import com.example.ocula_app.data.remote.quiz.QuizAttemptResultDto
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MaterialProgressDto(
    val id: String,
    @SerialName("enrollment_id") val enrollmentId: String,
    @SerialName("material_id") val materialId: String,
    val status: String,
    @SerialName("first_opened_at") val firstOpenedAt: String? = null,
    @SerialName("last_accessed_at") val lastAccessedAt: String? = null,
    @SerialName("completed_at") val completedAt: String? = null,
    @SerialName("created_at") val createdAt: String,
    @SerialName("updated_at") val updatedAt: String,
)

@Serializable
data class MaterialCompletionDto(
    @SerialName("material_id") val materialId: String,
    val status: String,
    @SerialName("first_opened_at") val firstOpenedAt: String? = null,
    @SerialName("last_accessed_at") val lastAccessedAt: String? = null,
    @SerialName("completed_at") val completedAt: String? = null,
)

@Serializable
data class StudentLearningProgressDto(
    @SerialName("enrollment_id") val enrollmentId: String,
    @SerialName("learning_space_id") val learningSpaceId: String,
    val materials: List<MaterialCompletionDto>,
    @SerialName("quiz_attempts") val quizAttempts: List<QuizAttemptResultDto>,
)

@Serializable
data class UpdateMaterialProgressRequestDto(
    val status: String,
    @SerialName("accessed_at") val accessedAt: String? = null,
)
