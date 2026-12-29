package com.example.ocula_app.feature.student.learning

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun StudentMaterialRoute(
    viewModel: StudentMaterialViewModel,
    onNavigateBack: (progressChanged: Boolean) -> Unit,
    onNavigateToReader: (attachmentId: String) -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(viewModel.effects) {
        viewModel.effects.collect { effect ->
            when (effect) {
                StudentMaterialEffect.NavigateBack -> onNavigateBack(uiState.progressChanged)
            }
        }
    }

    StudentMaterialScreen(
        uiState = uiState,
        onBack = { viewModel.onBack() },
        onRetry = { viewModel.onRetry() },
        onMarkCompleted = { viewModel.onMarkCompleted() },
        onDismissUpdateProgressError = { viewModel.onDismissUpdateProgressError() },
        onDownloadAttachment = { attachment -> viewModel.downloadAndOpenAttachment(context, attachment) },
        onNavigateToReader = onNavigateToReader,
    )
}
