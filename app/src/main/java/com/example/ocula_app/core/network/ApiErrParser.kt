package com.example.ocula_app.core.network

import com.example.ocula_app.core.common.AppError
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.json.Json
import retrofit2.Response

class ApiErrorParser(
    private val json: Json = NetworkJson,
) {
    fun fromThrowable(throwable: Throwable): AppError {
        if (throwable is CancellationException) throw throwable

        return when (throwable) {
            is SocketTimeoutException -> AppError.Timeout
            is UnknownHostException, is ConnectException, is IOException -> AppError.Network
            else -> AppError.Unexpected
        }
    }

    fun fromResponse(response: Response<*>): AppError {
        val status = response.code()
        if (status == 422) return AppError.Unexpected

        val rawBody = try {
            response.errorBody()?.string()
        } catch (_: IOException) {
            null
        }

        if (rawBody.isNullOrBlank()) return AppError.Unexpected

        val errorDto = runCatching {
            json.decodeFromString<ApiErrorEnvelope>(rawBody).error
        }.getOrNull() ?: return AppError.Unexpected

        val fields = if (status == 400) {
            errorDto.details.orEmpty().associate { it.field to it.reason }
        } else {
            emptyMap()
        }

        val retryAfterSeconds = if (status == 429) {
            response.headers()["Retry-After"]?.trim()?.toIntOrNull()
        } else {
            null
        }

        val requestId = errorDto.requestId ?: response.headers()[RequestIdInterceptor.HEADER_REQUEST_ID]

        return AppError.Api(
            httpStatus = status,
            code = errorDto.code,
            message = errorDto.message,
            fields = fields,
            retryAfterSeconds = retryAfterSeconds,
            requestId = requestId,
        )
    }
}