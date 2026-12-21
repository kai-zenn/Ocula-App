package com.example.ocula_app.domain.repository

import com.example.ocula_app.core.common.AppResult
import com.example.ocula_app.domain.model.ContentStatus
import com.example.ocula_app.domain.model.Material
import com.example.ocula_app.domain.model.PublicationStatus
import com.example.ocula_app.domain.model.Subject
import com.example.ocula_app.domain.model.Topic
import kotlinx.serialization.json.JsonObject

interface TeacherContentRepository {
    suspend fun getSubjects(spaceId: String): AppResult<List<Subject>>
    suspend fun createSubject(
        spaceId: String,
        title: String,
        description: String?,
        position: Int = 0,
    ): AppResult<Subject>
    suspend fun updateSubject(
        subjectId: String,
        title: String? = null,
        description: String? = null,
        position: Int? = null,
        status: ContentStatus? = null,
    ): AppResult<Subject>

    suspend fun getTopics(subjectId: String): AppResult<List<Topic>>
    suspend fun createTopic(
        subjectId: String,
        title: String,
        description: String?,
        position: Int = 0,
    ): AppResult<Topic>
    suspend fun updateTopic(
        topicId: String,
        title: String? = null,
        description: String? = null,
        position: Int? = null,
        status: ContentStatus? = null,
    ): AppResult<Topic>

    suspend fun getMaterials(topicId: String): AppResult<List<Material>>
    suspend fun getMaterial(materialId: String): AppResult<Material>
    suspend fun createMaterial(
        topicId: String,
        title: String,
        description: String?,
        contentJson: JsonObject?,
        position: Int = 0,
    ): AppResult<Material>
    suspend fun updateMaterial(
        materialId: String,
        title: String? = null,
        description: String? = null,
        contentJson: JsonObject? = null,
        position: Int? = null,
        publicationStatus: PublicationStatus? = null,
    ): AppResult<Material>
    suspend fun publishMaterial(materialId: String): AppResult<Material>
}
