package com.example.ocula_app.core.common

sealed interface AppResult<out T> {
    data class Success<T>(val value: T) : AppResult<T>
    data class Failure(val error: AppError) : AppResult<Nothing>
}

sealed interface AppError {
    data object Network : AppError
    data object Timeout : AppError
    data class Api(
        val httpStatus: Int,
        val code: String,
        val message: String,
        val fields: Map<String, String> = emptyMap(),
        val retryAfterSeconds: Int? = null,
        val requestId: String? = null,
    ) : AppError
    data object Unexpected : AppError
}