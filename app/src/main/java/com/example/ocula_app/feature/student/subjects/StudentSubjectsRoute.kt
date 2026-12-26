package com.example.ocula_app.feature.student.subjects

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun StudentSubjectsRoute(
    viewModel: StudentSubjectsViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToTopics: (spaceId: String, subjectId: String, enrollmentId: String) -> Unit,
    onNavigateToQuiz: (enrollmentId: String, quizId: String, publishedVersionId: String) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel.effects) {
        viewModel.effects.collect { effect ->
            when (effect) {
                StudentSubjectsEffect.NavigateBack -> onNavigateBack()
                is StudentSubjectsEffect.NavigateToTopics -> onNavigateToTopics(
                    effect.spaceId,
                    effect.subjectId,
                    effect.enrollmentId,
                )
                is StudentSubjectsEffect.NavigateToQuiz -> onNavigateToQuiz(
                    effect.enrollmentId,
                    effect.quizId,
                    effect.publishedVersionId,
                )
            }
        }
    }

    StudentSubjectsScreen(
        uiState = uiState,
        onBack = { viewModel.onBack() },
        onRetry = { viewModel.onRefresh() },
        onSelectTab = { viewModel.onSelectTab(it) },
        onOpenSubject = { viewModel.onOpenSubject(it) },
        onOpenQuiz = { quizId, publishedVersionId -> viewModel.onOpenQuiz(quizId, publishedVersionId) },
    )
}
