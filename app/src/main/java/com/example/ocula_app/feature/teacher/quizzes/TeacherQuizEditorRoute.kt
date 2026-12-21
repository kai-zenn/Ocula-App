package com.example.ocula_app.feature.teacher.quizzes

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun TeacherQuizEditorRoute(
    viewModel: TeacherQuizEditorViewModel,
    onNavigateBack: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(viewModel.effects) {
        viewModel.effects.collect { effect ->
            when (effect) {
                TeacherQuizEditorEffect.NavigateBack -> onNavigateBack()
                is TeacherQuizEditorEffect.ShowMessage -> {
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    TeacherQuizEditorScreen(
        state = uiState,
        onBackClick = { viewModel.onBackClick() },
        onTitleChanged = { viewModel.onTitleChanged(it) },
        onDescChanged = { viewModel.onDescChanged(it) },
        onSaveQuizMetadata = { viewModel.saveQuizMetadata() },
        onUpdateQuizStatus = { viewModel.updateQuizStatus(it) },
        onCreateVersionClick = { viewModel.createVersion() },
        onSelectVersion = { versionId -> viewModel.selectVersion(versionId) },
        onInstructionsChanged = { viewModel.onInstructionsChanged(it) },
        onMaxAttemptsChanged = { viewModel.onMaxAttemptsChanged(it) },
        onSaveVersionSettings = { viewModel.saveVersionSettings() },
        onQuestionTextChanged = { viewModel.onQuestionTextChanged(it) },
        onOptionTextChanged = { index, text -> viewModel.onOptionTextChanged(index, text) },
        onCorrectOptionSelected = { index -> viewModel.onCorrectOptionSelected(index) },
        onAddQuestionClick = { viewModel.addQuestion() },
        onDeleteQuestionClick = { questionId -> viewModel.deleteQuestion(questionId) },
        onPublishVersionClick = { viewModel.publishVersion() },
        onRetryClick = { uiState.quizId?.let { id -> viewModel.loadQuizDetail(id, preserveActiveVersionId = true) } },
    )
}
