package com.example.ocula_app.feature.teacher.common

import com.example.ocula_app.core.common.AppError

fun formatContentError(error: AppError): String {
    return when (error) {
        AppError.Network -> "Gagal terhubung ke jaringan. Periksa koneksi internet Anda."
        AppError.Timeout -> "Koneksi waktu habis. Silakan coba lagi."
        is AppError.Api -> {
            when (error.code) {
                "NOT_FOUND" -> error.message.ifBlank { "Data tidak ditemukan." }
                "CONFLICT" -> error.message.ifBlank { "Gagal memperbarui: konten telah dipublikasikan/diarsipkan atau draft kuis ganda." }
                "VALIDATION_ERROR" -> {
                    if (error.fields.isNotEmpty()) {
                        error.fields.values.joinToString("\n")
                    } else {
                        error.message.ifBlank { "Data yang dimasukkan tidak valid." }
                    }
                }
                "RATE_LIMITED" -> {
                    if (error.retryAfterSeconds != null) {
                        "Terlalu banyak permintaan. Silakan tunggu ${error.retryAfterSeconds} detik."
                    } else {
                        "Terlalu banyak permintaan. Silakan tunggu beberapa saat lagi."
                    }
                }
                else -> error.message.ifBlank { "Terjadi kesalahan pada server." }
            }
        }
        AppError.Unexpected -> "Terjadi kesalahan sistem tidak terduga."
    }
}
