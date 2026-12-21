package com.example.ocula_app.data.remote.content

import com.example.ocula_app.core.network.ApiEnvelope
import com.example.ocula_app.core.network.Authenticated
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

interface TeacherContentApi {
    @GET("api/v1/teacher/learning-spaces/{id}/subjects")
    @Authenticated
    suspend fun getSubjects(
        @Path("id") spaceId: String,
    ): Response<ApiEnvelope<List<SubjectResponseDto>>>

    @POST("api/v1/teacher/learning-spaces/{id}/subjects")
    @Authenticated
    suspend fun createSubject(
        @Path("id") spaceId: String,
        @Body body: CreateSubjectRequestDto,
    ): Response<ApiEnvelope<SubjectResponseDto>>

    @PATCH("api/v1/teacher/subjects/{subjectId}")
    @Authenticated
    suspend fun updateSubject(
        @Path("subjectId") subjectId: String,
        @Body body: UpdateSubjectRequestDto,
    ): Response<ApiEnvelope<SubjectResponseDto>>

    @GET("api/v1/teacher/subjects/{subjectId}/topics")
    @Authenticated
    suspend fun getTopics(
        @Path("subjectId") subjectId: String,
    ): Response<ApiEnvelope<List<TopicResponseDto>>>

    @POST("api/v1/teacher/subjects/{subjectId}/topics")
    @Authenticated
    suspend fun createTopic(
        @Path("subjectId") subjectId: String,
        @Body body: CreateTopicRequestDto,
    ): Response<ApiEnvelope<TopicResponseDto>>

    @PATCH("api/v1/teacher/topics/{topicId}")
    @Authenticated
    suspend fun updateTopic(
        @Path("topicId") topicId: String,
        @Body body: UpdateTopicRequestDto,
    ): Response<ApiEnvelope<TopicResponseDto>>

    @GET("api/v1/teacher/topics/{topicId}/materials")
    @Authenticated
    suspend fun getMaterials(
        @Path("topicId") topicId: String,
    ): Response<ApiEnvelope<List<MaterialResponseDto>>>

    @POST("api/v1/teacher/topics/{topicId}/materials")
    @Authenticated
    suspend fun createMaterial(
        @Path("topicId") topicId: String,
        @Body body: CreateMaterialRequestDto,
    ): Response<ApiEnvelope<MaterialResponseDto>>

    @GET("api/v1/teacher/materials/{materialId}")
    @Authenticated
    suspend fun getMaterial(
        @Path("materialId") materialId: String,
    ): Response<ApiEnvelope<MaterialResponseDto>>

    @PATCH("api/v1/teacher/materials/{materialId}")
    @Authenticated
    suspend fun updateMaterial(
        @Path("materialId") materialId: String,
        @Body body: UpdateMaterialRequestDto,
    ): Response<ApiEnvelope<MaterialResponseDto>>

    @POST("api/v1/teacher/materials/{materialId}/publish")
    @Authenticated
    suspend fun publishMaterial(
        @Path("materialId") materialId: String,
    ): Response<ApiEnvelope<MaterialResponseDto>>
}
