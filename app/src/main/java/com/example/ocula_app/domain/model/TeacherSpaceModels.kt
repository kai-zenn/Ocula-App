package com.example.ocula_app.domain.model

enum class SpaceStatus {
    ACTIVE,
    ARCHIVED;

    companion object {
        fun fromString(raw: String?): SpaceStatus {
            return when (raw?.uppercase()) {
                "ARCHIVED" -> ARCHIVED
                else -> ACTIVE
            }
        }
    }
}

data class LearningSpace(
    val id: String,
    val teacherAccountId: String,
    val name: String,
    val description: String?,
    val status: SpaceStatus,
    val createdAt: String,
    val updatedAt: String,
)

data class JoinCode(
    val id: String,
    val learningSpaceId: String,
    val code: String?,
    val expiresAt: String?,
    val maxUses: Int?,
    val usageCount: Int,
    val revokedAt: String?,
    val createdAt: String,
)

data class StudentAccount(
    val id: String,
    val role: String,
    val displayName: String,
    val email: String?,
    val status: String,
    val createdAt: String,
)

data class Enrollment(
    val id: String,
    val learningSpaceId: String,
    val studentAccountId: String,
    val joinCodeId: String?,
    val status: String,
    val joinedAt: String,
    val endedAt: String?,
    val createdAt: String,
)

data class LearningSpaceStudent(
    val enrollment: Enrollment,
    val student: StudentAccount,
)
