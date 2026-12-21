package com.example.ocula_app.domain.repository

import com.example.ocula_app.core.common.AppResult
import com.example.ocula_app.domain.model.QuizAttemptResult
import com.example.ocula_app.domain.model.StudentQuizSummary
import com.example.ocula_app.domain.model.StudentQuizVersion
import com.example.ocula_app.domain.model.SubmittedQuizAnswer

interface StudentQuizRepository {
    suspend fun getQuizzes(topicId: String): AppResult<List<StudentQuizSummary>>
    suspend fun getQuizDetail(quizId: String): AppResult<StudentQuizVersion>
    suspend fun startAttempt(enrollmentId: String, quizVersionId: String, clientAttemptId: String): AppResult<QuizAttemptResult>
    suspend fun submitAttempt(enrollmentId: String, attemptId: String, answers: List<SubmittedQuizAnswer>): AppResult<QuizAttemptResult>
    suspend fun getAttempts(enrollmentId: String): AppResult<List<QuizAttemptResult>>
    suspend fun getAttemptDetail(enrollmentId: String, attemptId: String): AppResult<QuizAttemptResult>
}
