package com.example.ocula_app.domain.repository

import com.example.ocula_app.core.common.AppResult
import com.example.ocula_app.domain.model.MaterialProgress
import com.example.ocula_app.domain.model.MaterialProgressStatus
import com.example.ocula_app.domain.model.StudentLearningProgress

interface StudentProgressRepository {
    suspend fun getLearningProgress(enrollmentId: String): AppResult<StudentLearningProgress>
    suspend fun updateMaterialProgress(
        enrollmentId: String,
        materialId: String,
        status: MaterialProgressStatus,
        accessedAt: String?,
    ): AppResult<MaterialProgress>
    suspend fun getMaterialProgress(enrollmentId: String, materialId: String): AppResult<MaterialProgress>
}
