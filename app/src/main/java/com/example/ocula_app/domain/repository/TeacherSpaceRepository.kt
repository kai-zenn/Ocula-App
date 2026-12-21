package com.example.ocula_app.domain.repository

import com.example.ocula_app.core.common.AppResult
import com.example.ocula_app.domain.model.Enrollment
import com.example.ocula_app.domain.model.JoinCode
import com.example.ocula_app.domain.model.LearningSpace
import com.example.ocula_app.domain.model.LearningSpaceStudent
import com.example.ocula_app.domain.model.SpaceStatus

interface TeacherSpaceRepository {
    suspend fun getLearningSpaces(): AppResult<List<LearningSpace>>
    suspend fun getLearningSpace(id: String): AppResult<LearningSpace>
    suspend fun createLearningSpace(name: String, description: String?): AppResult<LearningSpace>
    suspend fun updateLearningSpace(
        id: String,
        name: String? = null,
        description: String? = null,
        status: SpaceStatus? = null,
    ): AppResult<LearningSpace>
    suspend fun getJoinCodes(spaceId: String): AppResult<List<JoinCode>>
    suspend fun createJoinCode(
        spaceId: String,
        expiresAt: String? = null,
        maxUses: Int? = null,
    ): AppResult<JoinCode>
    suspend fun revokeJoinCode(spaceId: String, codeId: String): AppResult<Unit>
    suspend fun getStudents(spaceId: String): AppResult<List<LearningSpaceStudent>>
    suspend fun removeStudent(enrollmentId: String): AppResult<Enrollment>
}
