package com.example.ocula_app.data.remote.content

import com.example.ocula_app.core.network.ApiEnvelope
import com.example.ocula_app.core.network.Authenticated
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path

interface StudentContentApi {
    @GET("api/v1/student/learning-spaces/{spaceId}/subjects")
    @Authenticated
    suspend fun getSubjects(
        @Path("spaceId") spaceId: String,
    ): Response<ApiEnvelope<List<SubjectResponseDto>>>

    @GET("api/v1/student/subjects/{subjectId}/topics")
    @Authenticated
    suspend fun getTopics(
        @Path("subjectId") subjectId: String,
    ): Response<ApiEnvelope<List<TopicResponseDto>>>

    @GET("api/v1/student/topics/{topicId}/materials")
    @Authenticated
    suspend fun getMaterials(
        @Path("topicId") topicId: String,
    ): Response<ApiEnvelope<List<MaterialResponseDto>>>

    @GET("api/v1/student/materials/{materialId}")
    @Authenticated
    suspend fun getMaterial(
        @Path("materialId") materialId: String,
    ): Response<ApiEnvelope<MaterialResponseDto>>
}
