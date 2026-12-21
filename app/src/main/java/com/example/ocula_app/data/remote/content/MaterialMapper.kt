package com.example.ocula_app.data.remote.content

import com.example.ocula_app.domain.model.ContentStatus
import com.example.ocula_app.domain.model.Material
import com.example.ocula_app.domain.model.MaterialBlock
import com.example.ocula_app.domain.model.MaterialContent
import com.example.ocula_app.domain.model.PublicationStatus
import com.example.ocula_app.domain.model.Subject
import com.example.ocula_app.domain.model.Topic
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

fun SubjectResponseDto.toDomain(): Subject {
    val statusEnum = ContentStatus.fromString(status)
        ?: throw IllegalArgumentException("Unknown subject status: $status")
    return Subject(
        id = id,
        learningSpaceId = learningSpaceId,
        title = title,
        description = description?.ifBlank { null },
        position = position,
        status = statusEnum,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )
}

fun TopicResponseDto.toDomain(): Topic {
    val statusEnum = ContentStatus.fromString(status)
        ?: throw IllegalArgumentException("Unknown topic status: $status")
    return Topic(
        id = id,
        subjectId = subjectId,
        title = title,
        description = description?.ifBlank { null },
        position = position,
        status = statusEnum,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )
}

fun JsonObject?.toMaterialContent(): MaterialContent {
    if (this == null) return MaterialContent(emptyList())

    val blocksArray = try {
        this["blocks"]?.jsonArray
    } catch (_: Exception) {
        null
    } ?: return MaterialContent(emptyList())

    val blocks = blocksArray.mapNotNull { element ->
        runCatching {
            val obj = element.jsonObject
            val type = obj["type"]?.jsonPrimitive?.content ?: return@mapNotNull null
            when (type.uppercase()) {
                "TEXT" -> {
                    val text = obj["text"]?.jsonPrimitive?.content.orEmpty()
                    MaterialBlock.Text(text)
                }
                else -> MaterialBlock.Unsupported(type)
            }
        }.getOrNull()
    }

    return MaterialContent(blocks)
}

fun MaterialResponseDto.toDomain(): Material {
    val statusEnum = PublicationStatus.fromString(publicationStatus)
        ?: throw IllegalArgumentException("Unknown material status: $publicationStatus")
    return Material(
        id = id,
        topicId = topicId,
        title = title,
        description = description?.ifBlank { null },
        contentJson = contentJson,
        content = contentJson.toMaterialContent(),
        position = position,
        publicationStatus = statusEnum,
        createdAt = createdAt,
        updatedAt = updatedAt,
        publishedAt = publishedAt,
    )
}
