package com.example.ocula_app.data.remote.quiz

import com.example.ocula_app.core.network.ApiEnvelope
import com.example.ocula_app.core.network.Authenticated
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface StudentQuizApi {
    @GET("api/v1/student/topics/{topicId}/quizzes")
    @Authenticated
    suspend fun getQuizzes(
        @Path("topicId") topicId: String,
    ): Response<ApiEnvelope<List<StudentQuizSummaryDto>>>

    @GET("api/v1/student/quizzes/{quizId}")
    @Authenticated
    suspend fun getQuizDetail(
        @Path("quizId") quizId: String,
    ): Response<ApiEnvelope<StudentQuizVersionDto>>

    @POST("api/v1/student/enrollments/{enrollmentId}/quiz-attempts")
    @Authenticated
    suspend fun startAttempt(
        @Path("enrollmentId") enrollmentId: String,
        @Body body: StartQuizAttemptRequestDto,
    ): Response<ApiEnvelope<QuizAttemptResultDto>>

    @POST("api/v1/student/enrollments/{enrollmentId}/quiz-attempts/{attemptId}/submit")
    @Authenticated
    suspend fun submitAttempt(
        @Path("enrollmentId") enrollmentId: String,
        @Path("attemptId") attemptId: String,
        @Body body: SubmitQuizAttemptRequestDto,
    ): Response<ApiEnvelope<QuizAttemptResultDto>>

    @GET("api/v1/student/enrollments/{enrollmentId}/quiz-attempts")
    @Authenticated
    suspend fun getAttempts(
        @Path("enrollmentId") enrollmentId: String,
    ): Response<ApiEnvelope<List<QuizAttemptResultDto>>>

    @GET("api/v1/student/enrollments/{enrollmentId}/quiz-attempts/{attemptId}")
    @Authenticated
    suspend fun getAttemptDetail(
        @Path("enrollmentId") enrollmentId: String,
        @Path("attemptId") attemptId: String,
    ): Response<ApiEnvelope<QuizAttemptResultDto>>
}
