package com.example.ocula_app.feature.student.home

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun StudentHomeRoute(
    viewModel: StudentHomeViewModel,
    onNavigateToSubjects: (spaceId: String, enrollmentId: String) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(viewModel.effects) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is StudentHomeEffect.NavigateToSubjects -> onNavigateToSubjects(effect.spaceId, effect.enrollmentId)
                is StudentHomeEffect.ShowMessage -> {
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    StudentHomeScreen(
        uiState = uiState,
        onRefresh = { viewModel.onRefresh() },
        onJoinCodeChanged = { viewModel.onJoinCodeChanged(it) },
        onJoinSubmit = { viewModel.onJoinSubmit() },
        onLeaveSpace = { viewModel.onLeaveSpace(it) },
        onOpenSpace = { spaceId, enrollmentId -> viewModel.onOpenSpace(spaceId, enrollmentId) },
        onDismissError = { viewModel.onDismissError() },
    )
}
