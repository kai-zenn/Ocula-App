package com.example.ocula_app.feature.student.result

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun StudentQuizResultRoute(
    viewModel: StudentQuizResultViewModel,
    onNavigateToSubjects: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel.effects) {
        viewModel.effects.collect { effect ->
            when (effect) {
                StudentQuizResultEffect.NavigateToSubjects -> onNavigateToSubjects()
            }
        }
    }

    StudentQuizResultScreen(
        uiState = uiState,
        onNavigateToSubjects = { viewModel.onNavigateToSubjects() },
        onLoadHistory = { viewModel.onLoadHistory() },
        onRetryDetail = { viewModel.onRetryDetail() },
    )
}
