package com.example.ocula_app.data.remote.quiz

import com.example.ocula_app.core.network.ApiEnvelope
import com.example.ocula_app.core.network.Authenticated
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

interface TeacherQuizApi {
    @POST("api/v1/teacher/topics/{topicId}/quizzes")
    @Authenticated
    suspend fun createQuiz(
        @Path("topicId") topicId: String,
        @Body body: CreateQuizRequestDto,
    ): Response<ApiEnvelope<QuizResponseDto>>

    @GET("api/v1/teacher/topics/{topicId}/quizzes")
    @Authenticated
    suspend fun getQuizzes(
        @Path("topicId") topicId: String,
    ): Response<ApiEnvelope<List<QuizResponseDto>>>

    @GET("api/v1/teacher/quizzes/{quizId}")
    @Authenticated
    suspend fun getQuizDetail(
        @Path("quizId") quizId: String,
    ): Response<ApiEnvelope<TeacherQuizDetailResponseDto>>

    @PATCH("api/v1/teacher/quizzes/{quizId}")
    @Authenticated
    suspend fun updateQuiz(
        @Path("quizId") quizId: String,
        @Body body: UpdateQuizRequestDto,
    ): Response<ApiEnvelope<QuizResponseDto>>

    @POST("api/v1/teacher/quizzes/{quizId}/versions")
    @Authenticated
    suspend fun createQuizVersion(
        @Path("quizId") quizId: String,
        @Body body: CreateQuizVersionRequestDto,
    ): Response<ApiEnvelope<TeacherQuizVersionResponseDto>>

    @GET("api/v1/teacher/quiz-versions/{versionId}")
    @Authenticated
    suspend fun getQuizVersion(
        @Path("versionId") versionId: String,
    ): Response<ApiEnvelope<TeacherQuizVersionResponseDto>>

    @PATCH("api/v1/teacher/quiz-versions/{versionId}")
    @Authenticated
    suspend fun updateQuizVersion(
        @Path("versionId") versionId: String,
        @Body body: UpdateQuizVersionRequestDto,
    ): Response<ApiEnvelope<TeacherQuizVersionResponseDto>>

    @POST("api/v1/teacher/quiz-versions/{versionId}/publish")
    @Authenticated
    suspend fun publishQuizVersion(
        @Path("versionId") versionId: String,
    ): Response<ApiEnvelope<TeacherQuizVersionResponseDto>>

    @POST("api/v1/teacher/quiz-versions/{versionId}/questions")
    @Authenticated
    suspend fun createQuestion(
        @Path("versionId") versionId: String,
        @Body body: CreateQuizQuestionRequestDto,
    ): Response<ApiEnvelope<TeacherQuizQuestionResponseDto>>

    @PATCH("api/v1/teacher/quiz-questions/{questionId}")
    @Authenticated
    suspend fun updateQuestion(
        @Path("questionId") questionId: String,
        @Body body: UpdateQuizQuestionRequestDto,
    ): Response<ApiEnvelope<TeacherQuizQuestionResponseDto>>

    @DELETE("api/v1/teacher/quiz-questions/{questionId}")
    @Authenticated
    suspend fun deleteQuestion(
        @Path("questionId") questionId: String,
    ): Response<Unit>

    @POST("api/v1/teacher/quiz-questions/{questionId}/options")
    @Authenticated
    suspend fun createOption(
        @Path("questionId") questionId: String,
        @Body body: CreateQuizOptionRequestDto,
    ): Response<ApiEnvelope<TeacherQuizOptionResponseDto>>

    @PATCH("api/v1/teacher/quiz-options/{optionId}")
    @Authenticated
    suspend fun updateOption(
        @Path("optionId") optionId: String,
        @Body body: UpdateQuizOptionRequestDto,
    ): Response<ApiEnvelope<TeacherQuizOptionResponseDto>>

    @DELETE("api/v1/teacher/quiz-options/{optionId}")
    @Authenticated
    suspend fun deleteOption(
        @Path("optionId") optionId: String,
    ): Response<Unit>
}
