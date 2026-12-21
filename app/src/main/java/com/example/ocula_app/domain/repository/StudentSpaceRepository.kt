package com.example.ocula_app.domain.repository

import com.example.ocula_app.core.common.AppResult
import com.example.ocula_app.domain.model.StudentEnrollment
import com.example.ocula_app.domain.model.StudentLearningSpace

interface StudentSpaceRepository {
    suspend fun getLearningSpaces(): AppResult<List<StudentLearningSpace>>
    suspend fun joinLearningSpace(code: String): AppResult<StudentEnrollment>
    suspend fun getEnrollments(): AppResult<List<StudentEnrollment>>
    suspend fun leaveEnrollment(enrollmentId: String): AppResult<StudentEnrollment>
}
