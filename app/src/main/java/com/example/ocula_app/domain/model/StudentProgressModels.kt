package com.example.ocula_app.domain.model

enum class MaterialProgressStatus {
    IN_PROGRESS,
    COMPLETED;

    companion object {
        fun fromString(raw: String?): MaterialProgressStatus? {
            return when (raw?.uppercase()) {
                "IN_PROGRESS" -> IN_PROGRESS
                "COMPLETED" -> COMPLETED
                else -> null
            }
        }
    }
}

data class MaterialProgress(
    val id: String,
    val enrollmentId: String,
    val materialId: String,
    val status: MaterialProgressStatus,
    val firstOpenedAt: String?,
    val lastAccessedAt: String?,
    val completedAt: String?,
    val createdAt: String,
    val updatedAt: String,
)

data class MaterialCompletion(
    val materialId: String,
    val status: MaterialProgressStatus,
    val firstOpenedAt: String?,
    val lastAccessedAt: String?,
    val completedAt: String?,
)

data class StudentLearningProgress(
    val enrollmentId: String,
    val learningSpaceId: String,
    val materials: List<MaterialCompletion>,
    val quizAttempts: List<QuizAttemptResult>,
)

data class UpdateMaterialProgressRequest(
    val status: MaterialProgressStatus,
    val accessedAt: String?,
)
