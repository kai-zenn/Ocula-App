package com.example.ocula_app.feature.student.result

import com.example.ocula_app.domain.model.QuizAttemptResult

data class StudentQuizResultUiState(
    val enrollmentId: String = "",
    val attemptId: String = "",
    val isLoadingDetail: Boolean = false,
    val detailError: String? = null,
    val attemptResult: QuizAttemptResult? = null,
    val showHistory: Boolean = false,
    val isLoadingHistory: Boolean = false,
    val historyError: String? = null,
    val historyAttempts: List<QuizAttemptResult>? = null,
)

sealed interface StudentQuizResultEffect {
    data object NavigateToSubjects : StudentQuizResultEffect
}
