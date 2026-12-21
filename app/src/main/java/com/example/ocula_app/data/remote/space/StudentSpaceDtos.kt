package com.example.ocula_app.data.remote.space

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class JoinLearningSpaceRequestDto(
    val code: String,
)

@Serializable
data class LearningSpaceDto(
    val id: String,
    @SerialName("teacher_account_id") val teacherAccountId: String,
    val name: String,
    val description: String? = null,
    val status: String,
    @SerialName("created_at") val createdAt: String,
    @SerialName("updated_at") val updatedAt: String,
)

typealias StudentLearningSpaceDto = LearningSpaceDto

@Serializable
data class EnrollmentDto(
    val id: String,
    @SerialName("learning_space_id") val learningSpaceId: String,
    @SerialName("student_account_id") val studentAccountId: String,
    @SerialName("join_code_id") val joinCodeId: String? = null,
    val status: String,
    @SerialName("joined_at") val joinedAt: String,
    @SerialName("ended_at") val endedAt: String? = null,
    @SerialName("created_at") val createdAt: String,
)
