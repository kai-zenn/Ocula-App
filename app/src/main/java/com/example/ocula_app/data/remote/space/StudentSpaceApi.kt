package com.example.ocula_app.data.remote.space

import com.example.ocula_app.core.network.ApiEnvelope
import com.example.ocula_app.core.network.Authenticated
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface StudentSpaceApi {
    @GET("api/v1/student/learning-spaces")
    @Authenticated
    suspend fun getLearningSpaces(): Response<ApiEnvelope<List<LearningSpaceDto>>>

    @POST("api/v1/student/enrollments")
    @Authenticated
    suspend fun joinLearningSpace(
        @Body body: JoinLearningSpaceRequestDto,
    ): Response<ApiEnvelope<EnrollmentDto>>

    @GET("api/v1/student/enrollments")
    @Authenticated
    suspend fun getEnrollments(): Response<ApiEnvelope<List<EnrollmentDto>>>

    @POST("api/v1/student/enrollments/{enrollmentId}/leave")
    @Authenticated
    suspend fun leaveEnrollment(
        @Path("enrollmentId") enrollmentId: String,
    ): Response<ApiEnvelope<EnrollmentDto>>
}
