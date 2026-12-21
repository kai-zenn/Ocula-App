package com.example.ocula_app.feature.teacher.materials

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun TeacherMaterialEditorRoute(
    viewModel: TeacherMaterialEditorViewModel,
    onNavigateBack: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(viewModel.effects) {
        viewModel.effects.collect { effect ->
            when (effect) {
                TeacherMaterialEditorEffect.NavigateBack -> onNavigateBack()
                is TeacherMaterialEditorEffect.ShowMessage -> {
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    TeacherMaterialEditorScreen(
        state = uiState,
        onBackClick = { viewModel.onBackClick() },
        onTitleChanged = { viewModel.onTitleChanged(it) },
        onDescChanged = { viewModel.onDescChanged(it) },
        onContentTextChanged = { viewModel.onContentTextChanged(it) },
        onSaveClick = { viewModel.saveMaterial() },
        onPublishClick = { viewModel.publishMaterial() },
        onArchiveClick = { viewModel.archiveMaterial() },
        onRetryClick = {
            viewModel.materialId?.let { id -> viewModel.loadMaterial(id) }
        },
    )
}
