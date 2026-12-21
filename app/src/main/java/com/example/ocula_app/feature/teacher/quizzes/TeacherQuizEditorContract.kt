package com.example.ocula_app.feature.teacher.quizzes

import com.example.ocula_app.domain.model.Quiz
import com.example.ocula_app.domain.model.QuizVersionStatus
import com.example.ocula_app.domain.model.QuizVersionSummary
import com.example.ocula_app.domain.model.TeacherQuizOption
import com.example.ocula_app.domain.model.TeacherQuizQuestion

data class TeacherQuizEditorUiState(
    val isLoading: Boolean = false,
    val isSavingQuiz: Boolean = false,
    val isCreatingVersion: Boolean = false,
    val isSavingQuestion: Boolean = false,
    val isPublishingVersion: Boolean = false,
    val quizId: String? = null,
    val quiz: Quiz? = null,
    val versions: List<QuizVersionSummary> = emptyList(),
    val activeVersionId: String? = null,
    val activeVersionNumber: Int = 1,
    val activeVersionStatus: QuizVersionStatus = QuizVersionStatus.DRAFT,
    val instructionsInput: String = "",
    val maxAttemptsInput: String = "1",
    val questions: List<TeacherQuizQuestion> = emptyList(),
    val titleInput: String = "",
    val descInput: String = "",
    val questionTextInput: String = "",
    val optionInputs: List<String> = listOf("", "", "", ""),
    val correctOptionIndex: Int = 0,
    val titleError: String? = null,
    val questionTextError: String? = null,
    val errorMessage: String? = null,
)

sealed interface TeacherQuizEditorEffect {
    data object NavigateBack : TeacherQuizEditorEffect
    data class ShowMessage(val message: String) : TeacherQuizEditorEffect
}
