package com.example.ocula_app.feature.teacher.topics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ocula_app.core.common.AppError
import com.example.ocula_app.core.common.UiState
import com.example.ocula_app.domain.model.ContentStatus
import com.example.ocula_app.domain.model.Material
import com.example.ocula_app.domain.model.MaterialContent
import com.example.ocula_app.domain.model.PublicationStatus
import com.example.ocula_app.domain.model.Quiz
import com.example.ocula_app.domain.model.QuizStatus
import com.example.ocula_app.domain.model.Topic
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

// Layar Pecahan (materi dan kuis dalam satu topik), mengikuti screenshot.
// Tidak ada HTML untuk layar ini, jadi acuannya screenshot.

@Composable
fun TeacherTopicDetailScreen(
    viewModel: TeacherTopicDetailViewModel,
    onNavigateBack: () -> Unit,
    onOpenMaterial: (String?) -> Unit,
    onOpenQuiz: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val actionError by viewModel.actionError.collectAsStateWithLifecycle()

    TopicDetailContent(
        uiState = uiState,
        actionError = actionError?.let(::formatErrorMessage),
        onBack = onNavigateBack,
        onRenameTopic = viewModel::renameTopic,
        onRetry = viewModel::load,
        onOpenMaterial = onOpenMaterial,
        onOpenQuiz = onOpenQuiz,
        modifier = modifier,
    )
}

@Composable
private fun TopicDetailContent(
    uiState: UiState<TopicDetailData>,
    actionError: String?,
    onBack: () -> Unit,
    onRenameTopic: (String, () -> Unit) -> Unit,
    onRetry: () -> Unit,
    onOpenMaterial: (String?) -> Unit,
    onOpenQuiz: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showRename by remember { mutableStateOf(false) }
    val data = (uiState as? UiState.Content)?.value

    OculaSolidSheetScreen(
        title = data?.topic?.title ?: "Topik",
        subtitle = data?.let { "Mata pelajaran: ${it.subjectTitle}" },
        onBack = onBack,
        modifier = modifier,
        scrollable = true,
        trailing = {
            if (data != null) {
                IconButton(onClick = { showRename = true }) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Ubah topik",
                        tint = Color.White,
                    )
                }
            }
        },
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
                    text = "Topik tidak ditemukan.",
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
                val value = state.value

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(text = "Materi", style = OculaSectionStyle)
                    value.materials.forEach { material ->
                        OculaRowCard(
                            title = material.title,
                            caption = materialStatusLabel(material.publicationStatus),
                            titleMaxLines = 2,
                            onClick = { onOpenMaterial(material.id) },
                        )
                    }
                    OculaOutlinedButton(
                        text = "Tambah materi",
                        onClick = { onOpenMaterial(null) },
                        icon = Icons.Rounded.Add,
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(text = "Kuis", style = OculaSectionStyle)
                    value.quizzes.forEach { quiz ->
                        OculaRowCard(
                            title = quiz.title,
                            caption = quizStatusLabel(quiz.status),
                            titleMaxLines = 2,
                            onClick = { onOpenQuiz(quiz.id) },
                        )
                    }
                    OculaOutlinedButton(
                        text = "Tambah kuis",
                        onClick = { onOpenQuiz(null) },
                        icon = Icons.Rounded.Add,
                    )
                }
            }
        }

        if (actionError != null) {
            Text(text = actionError, style = OculaCaption.copy(color = Error))
        }
    }

    if (showRename && data != null) {
        OculaNameDialog(
            title = "Ubah topik",
            label = "Nama topik",
            initialValue = data.topic.title,
            confirmText = "Simpan",
            onDismiss = { showRename = false },
            onConfirm = { name -> onRenameTopic(name) { showRename = false } },
        )
    }
}

private fun materialStatusLabel(status: PublicationStatus): String {
    return when (status) {
        PublicationStatus.DRAFT -> "Draf"
        PublicationStatus.PUBLISHED -> "Terbit"
        PublicationStatus.ARCHIVED -> "Diarsipkan"
    }
}

private fun quizStatusLabel(status: QuizStatus): String {
    return when (status) {
        QuizStatus.ACTIVE -> "Aktif"
        QuizStatus.ARCHIVED -> "Diarsipkan"
    }
}

private fun formatErrorMessage(error: AppError): String {
    return when (error) {
        AppError.Network -> "Gagal terhubung ke jaringan."
        AppError.Timeout -> "Koneksi waktu habis."
        is AppError.Api -> error.message
        AppError.Unexpected -> "Terjadi kesalahan tidak terduga."
    }
}

@Preview(name = "Pecahan (topik)", showBackground = true)
@Composable
private fun TeacherTopicDetailPreview() {
    OculaTheme {
        TopicDetailContent(
            uiState = UiState.Content(
                TopicDetailData(
                    subjectTitle = "Matematika",
                    topic = Topic("t1", "m1", "Pecahan", null, 0, ContentStatus.ACTIVE, "", ""),
                    materials = listOf(
                        Material(
                            id = "mt1", topicId = "t1", title = "Mengenal Pecahan Sederhana", description = null,
                            contentJson = null, content = MaterialContent(), position = 0,
                            publicationStatus = PublicationStatus.DRAFT, createdAt = "", updatedAt = "", publishedAt = null,
                        ),
                    ),
                    quizzes = listOf(
                        Quiz("q1", "t1", "Kuis Pecahan Dasar", null, QuizStatus.ACTIVE, "", ""),
                    ),
                ),
            ),
            actionError = null,
            onBack = {},
            onRenameTopic = { _, _ -> },
            onRetry = {},
            onOpenMaterial = {},
            onOpenQuiz = {},
        )
    }
}
