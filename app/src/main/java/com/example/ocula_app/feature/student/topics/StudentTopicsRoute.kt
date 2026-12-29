package com.example.ocula_app.feature.student.topics

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun StudentTopicsRoute(
    viewModel: StudentTopicsViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToMaterial: (enrollmentId: String, materialId: String) -> Unit,
    onNavigateToQuiz: (enrollmentId: String, quizId: String, publishedVersionId: String, quizTitle: String) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel.effects) {
        viewModel.effects.collect { effect ->
            when (effect) {
                StudentTopicsEffect.NavigateBack -> onNavigateBack()
                is StudentTopicsEffect.NavigateToMaterial -> onNavigateToMaterial(
                    effect.enrollmentId,
                    effect.materialId,
                )
                is StudentTopicsEffect.NavigateToQuiz -> onNavigateToQuiz(
                    effect.enrollmentId,
                    effect.quizId,
                    effect.publishedVersionId,
                    effect.quizTitle,
                )
            }
        }
    }

    StudentTopicsScreen(
        uiState = uiState,
        onBack = { viewModel.onBack() },
        onRetry = { viewModel.onRefresh() },
        onOpenMaterial = { viewModel.onOpenMaterial(it) },
        onOpenQuiz = { quizId, publishedVersionId, title -> viewModel.onOpenQuiz(quizId, publishedVersionId, title) },
    )
}
