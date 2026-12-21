package com.example.ocula_app.domain.repository

import com.example.ocula_app.core.common.AppResult
import com.example.ocula_app.domain.model.Material
import com.example.ocula_app.domain.model.Subject
import com.example.ocula_app.domain.model.Topic

interface StudentContentRepository {
    suspend fun getSubjects(spaceId: String): AppResult<List<Subject>>
    suspend fun getTopics(subjectId: String): AppResult<List<Topic>>
    suspend fun getMaterials(topicId: String): AppResult<List<Material>>
    suspend fun getMaterial(materialId: String): AppResult<Material>
}
