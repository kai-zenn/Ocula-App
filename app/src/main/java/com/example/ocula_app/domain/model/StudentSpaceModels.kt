package com.example.ocula_app.domain.model

enum class StudentSpaceStatus {
    ACTIVE,
    ARCHIVED;

    companion object {
        fun fromString(raw: String): StudentSpaceStatus {
            return when (raw.uppercase()) {
                "ACTIVE" -> ACTIVE
                "ARCHIVED" -> ARCHIVED
                else -> throw IllegalArgumentException("Unknown space status: $raw")
            }
        }
    }
}

enum class StudentEnrollmentStatus {
    ACTIVE,
    LEFT,
    REMOVED;

    companion object {
        fun fromString(raw: String): StudentEnrollmentStatus {
            return when (raw.uppercase()) {
                "ACTIVE" -> ACTIVE
                "LEFT" -> LEFT
                "REMOVED" -> REMOVED
                else -> throw IllegalArgumentException("Unknown enrollment status: $raw")
            }
        }
    }
}

data class StudentLearningSpace(
    val id: String,
    val teacherAccountId: String,
    val name: String,
    val description: String?,
    val status: StudentSpaceStatus,
    val createdAt: String,
    val updatedAt: String,
)

data class StudentEnrollment(
    val id: String,
    val learningSpaceId: String,
    val studentAccountId: String,
    val joinCodeId: String?,
    val status: StudentEnrollmentStatus,
    val joinedAt: String,
    val endedAt: String?,
    val createdAt: String,
)
