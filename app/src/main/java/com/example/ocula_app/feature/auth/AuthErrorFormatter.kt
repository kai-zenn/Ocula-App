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
                    val waitSec = error.retryAfterSeconds ?: 60
                    "Terlalu banyak percobaan login. Silakan tunggu $waitSec detik."
                }
                "VALIDATION_ERROR" -> {
                    if (error.fields.isNotEmpty()) {
                        error.fields.values.joinToString("\n")
                    } else {
                        error.message
                    }
                }
                else -> error.message
            }
        }
        AppError.Unexpected -> "Terjadi kesalahan sistem tidak terduga."
    }
}
