package com.example.ocula_app.data.remote.space

import com.example.ocula_app.domain.model.Enrollment
import com.example.ocula_app.domain.model.JoinCode
import com.example.ocula_app.domain.model.LearningSpace
import com.example.ocula_app.domain.model.LearningSpaceStudent
import com.example.ocula_app.domain.model.SpaceStatus
import com.example.ocula_app.domain.model.StudentAccount

fun LearningSpaceResponseDto.toDomain(): LearningSpace {
    return LearningSpace(
        id = id,
        teacherAccountId = teacherAccountId,
        name = name,
        description = description,
        status = SpaceStatus.fromString(status),
        createdAt = createdAt,
        updatedAt = updatedAt,
    )
}

fun JoinCodeResponseDto.toDomain(): JoinCode {
    return JoinCode(
        id = id,
        learningSpaceId = learningSpaceId,
        code = code,
        expiresAt = expiresAt,
        maxUses = maxUses,
        usageCount = usageCount,
        revokedAt = revokedAt,
        createdAt = createdAt,
    )
}

fun AccountResponseDto.toDomain(): StudentAccount {
    return StudentAccount(
        id = id,
        role = role,
        displayName = displayName,
        email = email,
        status = status,
        createdAt = createdAt,
    )
}

fun EnrollmentResponseDto.toDomain(): Enrollment {
    return Enrollment(
        id = id,
        learningSpaceId = learningSpaceId,
        studentAccountId = studentAccountId,
        joinCodeId = joinCodeId,
        status = status,
        joinedAt = joinedAt,
        endedAt = endedAt,
        createdAt = createdAt,
    )
}

fun LearningSpaceStudentResponseDto.toDomain(): LearningSpaceStudent {
    return LearningSpaceStudent(
        enrollment = enrollment.toDomain(),
        student = student.toDomain(),
    )
}
