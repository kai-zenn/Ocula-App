package com.example.ocula_app.data.remote.content

import com.example.ocula_app.core.network.ApiEnvelope
import com.example.ocula_app.core.network.Authenticated
import okhttp3.MultipartBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Streaming

interface MaterialAttachmentApi {
    @GET("api/v1/teacher/materials/{materialId}/attachments")
    @Authenticated
    suspend fun getTeacherAttachments(
        @Path("materialId") materialId: String,
    ): Response<ApiEnvelope<List<AttachmentResponseDto>>>

    @Multipart
    @POST("api/v1/teacher/materials/{materialId}/attachments")
    @Authenticated
    suspend fun uploadTeacherAttachment(
        @Path("materialId") materialId: String,
        @Part file: MultipartBody.Part,
    ): Response<ApiEnvelope<AttachmentResponseDto>>

    @DELETE("api/v1/teacher/material-attachments/{attachmentId}")
    @Authenticated
    suspend fun deleteTeacherAttachment(
        @Path("attachmentId") attachmentId: String,
    ): Response<Unit>

    @GET("api/v1/teacher/material-attachments/{attachmentId}/download")
    @Authenticated
    @Streaming
    suspend fun downloadTeacherAttachment(
        @Path("attachmentId") attachmentId: String,
    ): Response<ResponseBody>

    @GET("api/v1/student/materials/{materialId}/attachments")
    @Authenticated
    suspend fun getStudentAttachments(
        @Path("materialId") materialId: String,
    ): Response<ApiEnvelope<List<AttachmentResponseDto>>>

    @GET("api/v1/student/material-attachments/{attachmentId}/download")
    @Authenticated
    @Streaming
    suspend fun downloadStudentAttachment(
        @Path("attachmentId") attachmentId: String,
    ): Response<ResponseBody>
}
