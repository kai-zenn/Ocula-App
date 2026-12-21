package com.example.ocula_app.data.remote.content

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

@Serializable
data class CreateSubjectRequestDto(
    val title: String,
    val description: String? = null,
    val position: Int = 0,
)

@Serializable
data class UpdateSubjectRequestDto(
    val title: String? = null,
    val description: String? = null,
    val position: Int? = null,
    val status: String? = null,
)

@Serializable
data class SubjectResponseDto(
    val id: String,
    @SerialName("learning_space_id") val learningSpaceId: String,
    val title: String,
    val description: String? = null,
    val position: Int = 0,
    val status: String,
    @SerialName("created_at") val createdAt: String,
    @SerialName("updated_at") val updatedAt: String,
)

@Serializable
data class CreateTopicRequestDto(
    val title: String,
    val description: String? = null,
    val position: Int = 0,
)

@Serializable
data class UpdateTopicRequestDto(
    val title: String? = null,
    val description: String? = null,
    val position: Int? = null,
    val status: String? = null,
)

@Serializable
data class TopicResponseDto(
    val id: String,
    @SerialName("subject_id") val subjectId: String,
    val title: String,
    val description: String? = null,
    val position: Int = 0,
    val status: String,
    @SerialName("created_at") val createdAt: String,
    @SerialName("updated_at") val updatedAt: String,
)

@Serializable
data class CreateMaterialRequestDto(
    val title: String,
    val description: String? = null,
    @SerialName("content_json") val contentJson: JsonObject? = null,
    val position: Int = 0,
)

@Serializable
data class UpdateMaterialRequestDto(
    val title: String? = null,
    val description: String? = null,
    @SerialName("content_json") val contentJson: JsonObject? = null,
    val position: Int? = null,
    @SerialName("publication_status") val publicationStatus: String? = null,
)

@Serializable
data class MaterialResponseDto(
    val id: String,
    @SerialName("topic_id") val topicId: String,
    val title: String,
    val description: String? = null,
    @SerialName("content_json") val contentJson: JsonObject? = null,
    val position: Int = 0,
    @SerialName("publication_status") val publicationStatus: String,
    @SerialName("created_at") val createdAt: String,
    @SerialName("updated_at") val updatedAt: String,
    @SerialName("published_at") val publishedAt: String? = null,
)
