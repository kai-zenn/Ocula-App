package com.example.ocula_app.data.remote.auth

import com.example.ocula_app.core.network.ApiEnvelope
import com.example.ocula_app.core.network.Authenticated
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface AuthApi {
    @POST("api/v1/auth/teacher/login")
    suspend fun loginTeacher(
        @Body body: TeacherLoginRequestDto,
    ): Response<ApiEnvelope<AuthResponseDto>>

    @POST("api/v1/auth/student/login")
    suspend fun loginStudent(
        @Body body: StudentLoginRequestDto,
    ): Response<ApiEnvelope<AuthResponseDto>>

    @POST("api/v1/auth/teacher/register")
    suspend fun registerTeacher(
        @Body body: RegisterTeacherRequestDto,
    ): Response<ApiEnvelope<AuthResponseDto>>

    @POST("api/v1/auth/student/register")
    suspend fun registerStudent(
        @Body body: RegisterStudentRequestDto,
    ): Response<ApiEnvelope<AuthResponseDto>>

    @POST("api/v1/auth/logout")
    suspend fun logout(
        @Body body: LogoutRequestDto,
    ): Response<Unit>

    @GET("api/v1/auth/me")
    @Authenticated
    suspend fun me(): Response<ApiEnvelope<MeResponseDto>>
}