package com.example.ocula_app.feature.teacher.subjects

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun TeacherSubjectsRoute(
    viewModel: TeacherSubjectsViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToMaterialEditor: (topicId: String, materialId: String?) -> Unit,
    onNavigateToQuizEditor: (topicId: String, quizId: String?) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(viewModel.effects) {
        viewModel.effects.collect { effect ->
            when (effect) {
                TeacherSubjectsEffect.NavigateBack -> onNavigateBack()
                is TeacherSubjectsEffect.NavigateToMaterialEditor -> onNavigateToMaterialEditor(effect.topicId, effect.materialId)
                is TeacherSubjectsEffect.NavigateToQuizEditor -> onNavigateToQuizEditor(effect.topicId, effect.quizId)
                is TeacherSubjectsEffect.ShowMessage -> {
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    TeacherSubjectsScreen(
        state = uiState,
        onBackClick = { viewModel.onBackClick() },
        onAddSubjectClick = { viewModel.openCreateSubjectDialog() },
        onEditSubjectClick = { subject -> viewModel.openEditSubjectDialog(subject) },
        onToggleSubjectArchive = { subject -> viewModel.toggleSubjectArchive(subject) },
        onDismissSubjectDialog = { viewModel.closeSubjectDialog() },
        onSubjectTitleChanged = { viewModel.onSubjectTitleChanged(it) },
        onSubjectDescChanged = { viewModel.onSubjectDescChanged(it) },
        onSubmitSubject = { viewModel.submitSubject() },
        onAddTopicClick = { subjectId -> viewModel.openCreateTopicDialog(subjectId) },
        onEditTopicClick = { topic -> viewModel.openEditTopicDialog(topic) },
        onToggleTopicArchive = { topic -> viewModel.toggleTopicArchive(topic) },
        onDismissTopicDialog = { viewModel.closeTopicDialog() },
        onTopicTitleChanged = { viewModel.onTopicTitleChanged(it) },
        onTopicDescChanged = { viewModel.onTopicDescChanged(it) },
        onSubmitTopic = { viewModel.submitTopic() },
        onMaterialClick = { topicId, materialId -> viewModel.onMaterialClick(topicId, materialId) },
        onQuizClick = { topicId, quizId -> viewModel.onQuizClick(topicId, quizId) },
        onRetryClick = { viewModel.loadSubjectsAndTopics() },
    )
}
