package com.example.ocula_app.data.remote.space

import com.example.ocula_app.domain.model.StudentEnrollment
import com.example.ocula_app.domain.model.StudentEnrollmentStatus
import com.example.ocula_app.domain.model.StudentLearningSpace
import com.example.ocula_app.domain.model.StudentSpaceStatus

fun LearningSpaceDto.toDomain(): StudentLearningSpace {
    return StudentLearningSpace(
        id = id,
        teacherAccountId = teacherAccountId,
        name = name,
        description = description,
        status = StudentSpaceStatus.fromString(status),
        createdAt = createdAt,
        updatedAt = updatedAt,
    )
}

fun EnrollmentDto.toDomain(): StudentEnrollment {
    return StudentEnrollment(
        id = id,
        learningSpaceId = learningSpaceId,
        studentAccountId = studentAccountId,
        joinCodeId = joinCodeId,
        status = StudentEnrollmentStatus.fromString(status),
        joinedAt = joinedAt,
        endedAt = endedAt,
        createdAt = createdAt,
    )
}
