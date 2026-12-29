package com.example.ocula_app.feature.student.quizz

import com.example.ocula_app.domain.model.QuizAttemptResult
import com.example.ocula_app.domain.model.StudentQuizVersion

data class StudentQuizUiState(
    val enrollmentId: String = "",
    val quizId: String = "",
    val publishedVersionId: String = "",
    val clientAttemptId: String = "",
    val quizTitle: String = "Kuis",
    val statusText: String = "Belum dikerjakan",
    val lastScore: String = "-",
    val isLoadingQuiz: Boolean = false,
    val quizError: String? = null,
    val quizVersion: StudentQuizVersion? = null,
    val isStarting: Boolean = false,
    val startError: String? = null,
    val activeAttempt: QuizAttemptResult? = null,
    val currentQuestionIndex: Int = 0,
    val userAnswers: Map<String, String> = emptyMap(),
    val isSubmitting: Boolean = false,
    val submitError: String? = null,
    val showQuitDialog: Boolean = false,
)

sealed interface StudentQuizEffect {
    data object NavigateBack : StudentQuizEffect

    data class NavigateToResult(
        val enrollmentId: String,
        val attemptId: String,
    ) : StudentQuizEffect
}
