package com.example.ocula_app.feature.student.subjects

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun StudentSubjectsRoute(
    viewModel: StudentSubjectsViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToMaterial: (enrollmentId: String, materialId: String) -> Unit,
    onNavigateToQuiz: (enrollmentId: String, quizId: String, publishedVersionId: String) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel.effects) {
        viewModel.effects.collect { effect ->
            when (effect) {
                StudentSubjectsEffect.NavigateBack -> onNavigateBack()
                is StudentSubjectsEffect.NavigateToMaterial -> onNavigateToMaterial(
                    effect.enrollmentId,
                    effect.materialId,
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
        onRefresh = { viewModel.onRefresh() },
        onSelectSubject = { subjectId -> viewModel.onSelectSubject(subjectId) },
        onSelectTopic = { topicId -> viewModel.onSelectTopic(topicId) },
        onOpenMaterial = { materialId -> viewModel.onOpenMaterial(materialId) },
        onOpenQuiz = { quizId, publishedVersionId -> viewModel.onOpenQuiz(quizId, publishedVersionId) },
        onDismissError = { viewModel.onDismissError() },
    )
}
