package com.example.ocula_app.data.remote.space

import com.example.ocula_app.core.network.ApiEnvelope
import com.example.ocula_app.core.network.Authenticated
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

interface TeacherSpaceApi {
    @POST("api/v1/teacher/learning-spaces")
    @Authenticated
    suspend fun createLearningSpace(
        @Body body: CreateLearningSpaceRequestDto,
    ): Response<ApiEnvelope<LearningSpaceResponseDto>>

    @GET("api/v1/teacher/learning-spaces")
    @Authenticated
    suspend fun getLearningSpaces(): Response<ApiEnvelope<List<LearningSpaceResponseDto>>>

    @GET("api/v1/teacher/learning-spaces/{id}")
    @Authenticated
    suspend fun getLearningSpace(
        @Path("id") id: String,
    ): Response<ApiEnvelope<LearningSpaceResponseDto>>

    @PATCH("api/v1/teacher/learning-spaces/{id}")
    @Authenticated
    suspend fun updateLearningSpace(
        @Path("id") id: String,
        @Body body: UpdateLearningSpaceRequestDto,
    ): Response<ApiEnvelope<LearningSpaceResponseDto>>

    @POST("api/v1/teacher/learning-spaces/{id}/join-codes")
    @Authenticated
    suspend fun createJoinCode(
        @Path("id") spaceId: String,
        @Body body: CreateJoinCodeRequestDto,
    ): Response<ApiEnvelope<JoinCodeResponseDto>>

    @GET("api/v1/teacher/learning-spaces/{id}/join-codes")
    @Authenticated
    suspend fun getJoinCodes(
        @Path("id") spaceId: String,
    ): Response<ApiEnvelope<List<JoinCodeResponseDto>>>

    @DELETE("api/v1/teacher/learning-spaces/{id}/join-codes/{codeId}")
    @Authenticated
    suspend fun revokeJoinCode(
        @Path("id") spaceId: String,
        @Path("codeId") codeId: String,
    ): Response<Unit>

    @GET("api/v1/teacher/learning-spaces/{id}/enrollments")
    @Authenticated
    suspend fun getEnrollments(
        @Path("id") spaceId: String,
    ): Response<ApiEnvelope<List<LearningSpaceStudentResponseDto>>>

    @POST("api/v1/teacher/enrollments/{enrollmentId}/remove")
    @Authenticated
    suspend fun removeEnrollment(
        @Path("enrollmentId") enrollmentId: String,
    ): Response<ApiEnvelope<EnrollmentResponseDto>>
}
