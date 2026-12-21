package com.example.ocula_app.data.remote.content

import com.example.ocula_app.domain.model.MaterialBlock
import com.example.ocula_app.domain.model.MaterialContent
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

fun MaterialContent.toJsonObject(): JsonObject {
    val array = buildJsonArray {
        blocks.forEach { block ->
            when (block) {
                is MaterialBlock.Text -> {
                    add(buildJsonObject {
                        put("type", "TEXT")
                        put("text", block.text)
                    })
                }
                is MaterialBlock.TextBlock -> {
                    add(buildJsonObject {
                        put("type", "TEXT")
                        put("text", block.text)
                    })
                }
                is MaterialBlock.Unsupported -> {
                    add(buildJsonObject {
                        put("type", block.rawType)
                    })
                }
                is MaterialBlock.UnsupportedBlock -> {
                    add(buildJsonObject {
                        put("type", block.rawType)
                    })
                }
            }
        }
    }
    return buildJsonObject {
        put("blocks", array)
    }
}
