package com.example.ocula_app.feature.teacher.subjects

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ocula_app.core.common.AppError
import com.example.ocula_app.core.common.UiState
import com.example.ocula_app.domain.model.ContentStatus
import com.example.ocula_app.domain.model.Subject
import com.example.ocula_app.domain.model.Topic
import com.example.ocula_app.ui.components.OculaButtonLabelStyle
import com.example.ocula_app.ui.components.OculaNameDialog
import com.example.ocula_app.ui.components.OculaOutlinedButton
import com.example.ocula_app.ui.components.OculaRowCard
import com.example.ocula_app.ui.components.OculaSectionStyle
import com.example.ocula_app.ui.components.OculaSolidSheetScreen
import com.example.ocula_app.ui.theme.Error
import com.example.ocula_app.ui.theme.OculaBody
import com.example.ocula_app.ui.theme.OculaCaption
import com.example.ocula_app.ui.theme.OculaTheme
import com.example.ocula_app.ui.theme.PrimaryPressed
import com.example.ocula_app.ui.theme.TextSecondary

// Layar T6b Topik (daftar topik dalam satu mata pelajaran), mengikuti screenshot Matematika.

@Composable
fun TeacherSubjectDetailScreen(
    viewModel: TeacherSubjectDetailViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToTopic: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val actionError by viewModel.actionError.collectAsStateWithLifecycle()

    SubjectDetailContent(
        uiState = uiState,
        actionError = actionError?.let(::formatErrorMessage),
        onBack = onNavigateBack,
        onTopicClick = onNavigateToTopic,
        onRenameSubject = viewModel::renameSubject,
        onCreateTopic = viewModel::createTopic,
        onRetry = viewModel::load,
        modifier = modifier,
    )
}

@Composable
private fun SubjectDetailContent(
    uiState: UiState<SubjectDetailData>,
    actionError: String?,
    onBack: () -> Unit,
    onTopicClick: (String) -> Unit,
    onRenameSubject: (String, () -> Unit) -> Unit,
    onCreateTopic: (String, () -> Unit) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showRename by remember { mutableStateOf(false) }
    var showCreateTopic by remember { mutableStateOf(false) }
    val data = (uiState as? UiState.Content)?.value

    OculaSolidSheetScreen(
        title = data?.subject?.title ?: "Mata pelajaran",
        onBack = onBack,
        modifier = modifier,
        scrollable = true,
        trailing = {
            if (data != null) {
                IconButton(onClick = { showRename = true }) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Ubah mata pelajaran",
                        tint = Color.White,
                    )
                }
            }
        },
        floatingAction = if (data != null) subjectTopicFab { showCreateTopic = true } else null,
    ) {
        when (val state = uiState) {
            is UiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = PrimaryPressed)
                }
            }
            is UiState.Empty -> {
                Text(
                    text = "Mata pelajaran tidak ditemukan.",
                    style = OculaBody.copy(color = TextSecondary),
                )
            }
            is UiState.Error -> {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = formatErrorMessage(state.error),
                        style = OculaBody.copy(color = Error),
                    )
                    OculaOutlinedButton(text = "Coba lagi", onClick = onRetry)
                }
            }
            is UiState.Content -> {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "${state.value.topics.size} topik",
                        style = OculaCaption,
                    )
                    Text(text = "Topik", style = OculaSectionStyle)
                    state.value.topics.forEachIndexed { index, topic ->
                        OculaRowCard(
                            title = "${index + 1}. ${topic.title}",
                            onClick = { onTopicClick(topic.id) },
                        )
                    }
                }
                Spacer(modifier = Modifier.height(72.dp))
            }
        }

        if (actionError != null) {
            Text(text = actionError, style = OculaCaption.copy(color = Error))
        }
    }

    if (showRename && data != null) {
        OculaNameDialog(
            title = "Ubah mata pelajaran",
            label = "Nama mata pelajaran",
            initialValue = data.subject.title,
            confirmText = "Simpan",
            onDismiss = { showRename = false },
            onConfirm = { name -> onRenameSubject(name) { showRename = false } },
        )
    }

    if (showCreateTopic) {
        OculaNameDialog(
            title = "Topik baru",
            label = "Nama topik",
            initialValue = "",
            confirmText = "Buat topik",
            onDismiss = { showCreateTopic = false },
            onConfirm = { name -> onCreateTopic(name) { showCreateTopic = false } },
        )
    }
}

private fun subjectTopicFab(onClick: () -> Unit): @Composable BoxScope.() -> Unit = {
    ExtendedFloatingActionButton(
        onClick = onClick,
        icon = { Icon(imageVector = Icons.Rounded.Add, contentDescription = null) },
        text = { Text(text = "Topik", style = OculaButtonLabelStyle) },
        containerColor = PrimaryPressed,
        contentColor = Color.White,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .align(Alignment.BottomEnd)
            .navigationBarsPadding()
            .padding(end = 20.dp, bottom = 24.dp),
    )
}

private fun formatErrorMessage(error: AppError): String {
    return when (error) {
        AppError.Network -> "Gagal terhubung ke jaringan."
        AppError.Timeout -> "Koneksi waktu habis."
        is AppError.Api -> error.message
        AppError.Unexpected -> "Terjadi kesalahan tidak terduga."
    }
}

@Preview(name = "T6b Topik", showBackground = true)
@Composable
private fun TeacherSubjectDetailPreview() {
    OculaTheme {
        SubjectDetailContent(
            uiState = UiState.Content(
                SubjectDetailData(
                    subject = Subject("m1", "s1", "Matematika", null, 0, ContentStatus.ACTIVE, "", ""),
                    topics = listOf(
                        Topic("t1", "m1", "Pecahan", null, 0, ContentStatus.ACTIVE, "", ""),
                        Topic("t2", "m1", "Perbandingan", null, 1, ContentStatus.ACTIVE, "", ""),
                    ),
                ),
            ),
            actionError = null,
            onBack = {},
            onTopicClick = {},
            onRenameSubject = { _, _ -> },
            onCreateTopic = { _, _ -> },
            onRetry = {},
        )
    }
}
