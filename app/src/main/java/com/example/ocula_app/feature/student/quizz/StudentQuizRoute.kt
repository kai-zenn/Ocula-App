package com.example.ocula_app.feature.student.quizz

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import com.example.ocula_app.OculaApplication
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun StudentQuizRoute(
    viewModel: StudentQuizViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToResult: (enrollmentId: String, attemptId: String) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val gazeSource = (LocalContext.current.applicationContext as OculaApplication).container.gazeSource

    LaunchedEffect(viewModel.effects) {
        viewModel.effects.collect { effect ->
            when (effect) {
                StudentQuizEffect.NavigateBack -> onNavigateBack()
                is StudentQuizEffect.NavigateToResult -> onNavigateToResult(
                    effect.enrollmentId,
                    effect.attemptId,
                )
            }
        }
    }

    StudentQuizScreen(
        uiState = uiState,
        onBack = { viewModel.onBack() },
        onRetryLoad = { viewModel.onRetryLoad() },
        onStartAttempt = { viewModel.onStartAttempt() },
        onSelectOption = { questionId, optionId -> viewModel.onSelectOption(questionId, optionId) },
        onPreviousQuestion = { viewModel.onPreviousQuestion() },
        onNextQuestion = { viewModel.onNextQuestion() },
        onSubmitAttempt = { viewModel.onSubmitAttempt() },
        onDismissStartError = { viewModel.onDismissStartError() },
        onDismissSubmitError = { viewModel.onDismissSubmitError() },
        onConfirmQuit = { viewModel.onConfirmQuit() },
        onDismissQuit = { viewModel.onDismissQuitDialog() },
        gazeSource = gazeSource,
    )
}
