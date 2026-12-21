package com.example.ocula_app.data.remote.progress

import com.example.ocula_app.data.remote.quiz.toDomain
import com.example.ocula_app.domain.model.MaterialCompletion
import com.example.ocula_app.domain.model.MaterialProgress
import com.example.ocula_app.domain.model.MaterialProgressStatus
import com.example.ocula_app.domain.model.StudentLearningProgress

fun MaterialProgressDto.toDomain(): MaterialProgress {
    if (id.isBlank() || enrollmentId.isBlank() || materialId.isBlank()) {
        throw IllegalArgumentException("Missing required ID fields in MaterialProgressDto")
    }
    val statusEnum = MaterialProgressStatus.fromString(status)
        ?: throw IllegalArgumentException("Unknown material progress status: $status")
    return MaterialProgress(
        id = id,
        enrollmentId = enrollmentId,
        materialId = materialId,
        status = statusEnum,
        firstOpenedAt = firstOpenedAt,
        lastAccessedAt = lastAccessedAt,
        completedAt = completedAt,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )
}

fun MaterialCompletionDto.toDomain(): MaterialCompletion {
    if (materialId.isBlank()) {
        throw IllegalArgumentException("Missing required material ID in MaterialCompletionDto")
    }
    val statusEnum = MaterialProgressStatus.fromString(status)
        ?: throw IllegalArgumentException("Unknown material completion status: $status")
    return MaterialCompletion(
        materialId = materialId,
        status = statusEnum,
        firstOpenedAt = firstOpenedAt,
        lastAccessedAt = lastAccessedAt,
        completedAt = completedAt,
    )
}

fun StudentLearningProgressDto.toDomain(): StudentLearningProgress {
    if (enrollmentId.isBlank() || learningSpaceId.isBlank()) {
        throw IllegalArgumentException("Missing required ID fields in StudentLearningProgressDto")
    }
    val mappedMaterials = materials.map { it.toDomain() }
    val mappedAttempts = quizAttempts.map { it.toDomain() }

    return StudentLearningProgress(
        enrollmentId = enrollmentId,
        learningSpaceId = learningSpaceId,
        materials = mappedMaterials,
        quizAttempts = mappedAttempts,
    )
}
