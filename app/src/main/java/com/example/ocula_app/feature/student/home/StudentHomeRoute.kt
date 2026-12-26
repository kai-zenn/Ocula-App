package com.example.ocula_app.feature.student.home

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun StudentHomeRoute(
    viewModel: StudentHomeViewModel,
    onNavigateToSubjects: (spaceId: String, enrollmentId: String) -> Unit,
    onNavigateToProfile: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var showJoinSheet by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(viewModel.effects) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is StudentHomeEffect.NavigateToSubjects -> {
                    onNavigateToSubjects(effect.spaceId, effect.enrollmentId)
                }
                is StudentHomeEffect.ShowMessage -> {
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                }
                StudentHomeEffect.JoinSucceeded -> {
                    showJoinSheet = false
                }
            }
        }
    }

    StudentHomeScreen(
        uiState = uiState,
        showJoinSheet = showJoinSheet,
        onRefresh = { viewModel.onRefresh() },
        onOpenJoinSheet = { showJoinSheet = true },
        onDismissJoinSheet = { showJoinSheet = false },
        onJoinCodeChanged = { viewModel.onJoinCodeChanged(it) },
        onJoinSubmit = { viewModel.onJoinSubmit() },
        onOpenSpace = { spaceId, enrollmentId -> viewModel.onOpenSpace(spaceId, enrollmentId) },
        onDismissError = { viewModel.onDismissError() },
        onNavigateToProfile = onNavigateToProfile,
    )
}
