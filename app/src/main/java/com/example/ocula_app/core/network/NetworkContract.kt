package com.example.ocula_app.core.network

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Target(AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
annotation class Authenticated

@Serializable
data class ApiEnvelope<T>(
    val data: T,
)

@Serializable
data class ApiErrorEnvelope(
    val error: ApiErrorDto,
)

@Serializable
data class ApiErrorDto(
    val code: String,
    val message: String,
    val details: List<ApiErrorDetailDto>? = null,
    @SerialName("request_id") val requestId: String? = null,
)

@Serializable
data class ApiErrorDetailDto(
    val field: String,
    val reason: String,
)

val NetworkJson: Json = Json {
    ignoreUnknownKeys = true
    explicitNulls = false
    encodeDefaults = false
}