package com.example.ocula_app.domain.model

data class MaterialAttachment(
    val id: String,
    val materialId: String,
    val fileName: String,
    val fileType: String,
    val sizeBytes: Long,
    val createdAt: String,
)
