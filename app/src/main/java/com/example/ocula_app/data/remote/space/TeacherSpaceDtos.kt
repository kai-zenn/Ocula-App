package com.example.ocula_app.data.remote.space

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CreateLearningSpaceRequestDto(
    val name: String,
    val description: String? = null,
)

@Serializable
data class UpdateLearningSpaceRequestDto(
    val name: String? = null,
    val description: String? = null,
    val status: String? = null,
)

@Serializable
data class LearningSpaceResponseDto(
    val id: String,
    @SerialName("teacher_account_id") val teacherAccountId: String,
    val name: String,
    val description: String? = null,
    val status: String,
    @SerialName("created_at") val createdAt: String,
    @SerialName("updated_at") val updatedAt: String,
)

@Serializable
data class CreateJoinCodeRequestDto(
    @SerialName("expires_at") val expiresAt: String? = null,
    @SerialName("max_uses") val maxUses: Int? = null,
)

@Serializable
data class JoinCodeResponseDto(
    val id: String,
    @SerialName("learning_space_id") val learningSpaceId: String,
    val code: String? = null,
    @SerialName("expires_at") val expiresAt: String? = null,
    @SerialName("max_uses") val maxUses: Int? = null,
    @SerialName("usage_count") val usageCount: Int = 0,
    @SerialName("revoked_at") val revokedAt: String? = null,
    @SerialName("created_at") val createdAt: String,
)

@Serializable
data class EnrollmentResponseDto(
    val id: String,
    @SerialName("learning_space_id") val learningSpaceId: String,
    @SerialName("student_account_id") val studentAccountId: String,
    @SerialName("join_code_id") val joinCodeId: String? = null,
    val status: String,
    @SerialName("joined_at") val joinedAt: String,
    @SerialName("ended_at") val endedAt: String? = null,
    @SerialName("created_at") val createdAt: String,
)

@Serializable
data class AccountResponseDto(
    val id: String,
    val role: String,
    @SerialName("display_name") val displayName: String,
    val email: String? = null,
    val status: String,
    @SerialName("created_at") val createdAt: String,
)

@Serializable
data class LearningSpaceStudentResponseDto(
    val enrollment: EnrollmentResponseDto,
    val student: AccountResponseDto,
)
