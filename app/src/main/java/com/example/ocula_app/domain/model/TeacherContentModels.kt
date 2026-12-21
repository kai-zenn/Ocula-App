package com.example.ocula_app.domain.model

import kotlinx.serialization.json.JsonObject

enum class ContentStatus {
    ACTIVE,
    ARCHIVED;

    companion object {
        fun fromString(raw: String?): ContentStatus? {
            return when (raw?.uppercase()) {
                "ACTIVE" -> ACTIVE
                "ARCHIVED" -> ARCHIVED
                else -> null
            }
        }
    }
}

enum class PublicationStatus {
    DRAFT,
    PUBLISHED,
    ARCHIVED;

    companion object {
        fun fromString(raw: String?): PublicationStatus? {
            return when (raw?.uppercase()) {
                "DRAFT" -> DRAFT
                "PUBLISHED" -> PUBLISHED
                "ARCHIVED" -> ARCHIVED
                else -> null
            }
        }
    }
}

data class Subject(
    val id: String,
    val learningSpaceId: String,
    val title: String,
    val description: String?,
    val position: Int,
    val status: ContentStatus,
    val createdAt: String,
    val updatedAt: String,
)

data class Topic(
    val id: String,
    val subjectId: String,
    val title: String,
    val description: String?,
    val position: Int,
    val status: ContentStatus,
    val createdAt: String,
    val updatedAt: String,
)

sealed interface MaterialBlock {
    data class Text(val text: String) : MaterialBlock
    data class Unsupported(val rawType: String) : MaterialBlock
    data class TextBlock(val text: String) : MaterialBlock
    data class UnsupportedBlock(val rawType: String) : MaterialBlock
}

data class MaterialContent(
    val blocks: List<MaterialBlock> = emptyList(),
)

data class Material(
    val id: String,
    val topicId: String,
    val title: String,
    val description: String?,
    val contentJson: JsonObject?,
    val content: MaterialContent,
    val position: Int,
    val publicationStatus: PublicationStatus,
    val createdAt: String,
    val updatedAt: String,
    val publishedAt: String?,
)
