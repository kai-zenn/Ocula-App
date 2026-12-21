package com.example.ocula_app.feature.auth

import com.example.ocula_app.core.common.AppError

fun formatAuthError(error: AppError): String {
    return when (error) {
        AppError.Network -> "Gagal terhubung ke jaringan. Periksa koneksi internet Anda."
        AppError.Timeout -> "Koneksi waktu habis. Silakan coba lagi."
        is AppError.Api -> {
            when (error.code) {
                "INVALID_CREDENTIALS" -> "Email / Kode Siswa atau password / PIN yang Anda masukkan salah."
                "CONFLICT" -> "Email atau Kode Siswa sudah terdaftar."
                "ACCOUNT_SUSPENDED" -> "Akun Anda sedang tidak aktif."
                "RATE_LIMITED" -> {
                    if (error.retryAfterSeconds != null) {
                        "Terlalu banyak percobaan. Silakan tunggu ${error.retryAfterSeconds} detik."
                    } else {
                        "Terlalu banyak percobaan. Silakan tunggu beberapa saat lagi."
                    }
                }
                "VALIDATION_ERROR" -> {
                    if (error.fields.isNotEmpty()) {
                        error.fields.values.joinToString("\n")
                    } else {
                        error.message.ifBlank { "Data yang dimasukkan tidak valid." }
                    }
                }
                else -> error.message.ifBlank { "Terjadi kesalahan pada server." }
            }
        }
        AppError.Unexpected -> "Terjadi kesalahan sistem tidak terduga."
    }
}
