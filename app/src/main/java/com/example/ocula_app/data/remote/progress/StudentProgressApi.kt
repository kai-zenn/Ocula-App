package com.example.ocula_app.data.remote.progress

import com.example.ocula_app.core.network.ApiEnvelope
import com.example.ocula_app.core.network.Authenticated
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Path

interface StudentProgressApi {
    @GET("api/v1/student/enrollments/{enrollmentId}/progress")
    @Authenticated
    suspend fun getLearningProgress(
        @Path("enrollmentId") enrollmentId: String,
    ): Response<ApiEnvelope<StudentLearningProgressDto>>

    @PUT("api/v1/student/enrollments/{enrollmentId}/materials/{materialId}/progress")
    @Authenticated
    suspend fun updateMaterialProgress(
        @Path("enrollmentId") enrollmentId: String,
        @Path("materialId") materialId: String,
        @Body body: UpdateMaterialProgressRequestDto,
    ): Response<ApiEnvelope<MaterialProgressDto>>

    @GET("api/v1/student/enrollments/{enrollmentId}/materials/{materialId}/progress")
    @Authenticated
    suspend fun getMaterialProgress(
        @Path("enrollmentId") enrollmentId: String,
        @Path("materialId") materialId: String,
    ): Response<ApiEnvelope<MaterialProgressDto>>
}
