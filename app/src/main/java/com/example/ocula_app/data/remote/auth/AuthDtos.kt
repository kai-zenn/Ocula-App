package com.example.ocula_app.data.remote.auth

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TeacherLoginRequestDto(
    val email: String,
    val password: String,
)

@Serializable
data class StudentLoginRequestDto(
    @SerialName("student_code") val studentCode: String,
    val pin: String,
)

@Serializable
data class RegisterTeacherRequestDto(
    @SerialName("display_name") val displayName: String,
    val email: String,
    val password: String,
)

@Serializable
data class RegisterStudentRequestDto(
    @SerialName("display_name") val displayName: String,
    @SerialName("student_code") val studentCode: String,
    val pin: String,
)

@Serializable
data class RefreshRequestDto(
    @SerialName("refresh_token") val refreshToken: String,
)

@Serializable
data class LogoutRequestDto(
    @SerialName("refresh_token") val refreshToken: String,
)

@Serializable
data class AuthUserDto(
    val id: String,
    @SerialName("display_name") val displayName: String,
    val email: String? = null,
    val role: String,
    @SerialName("institution_name") val institutionName: String? = null,
)

@Serializable
data class AuthResponseDto(
    @SerialName("token_type") val tokenType: String? = null,
    @SerialName("access_token") val accessToken: String,
    @SerialName("refresh_token") val refreshToken: String,
    @SerialName("access_token_expires_in") val accessTokenExpiresIn: Long,
    @SerialName("refresh_token_expires_in") val refreshTokenExpiresIn: Long,
    val user: AuthUserDto,
)

@Serializable
data class MeResponseDto(
    val user: AuthUserDto,
)