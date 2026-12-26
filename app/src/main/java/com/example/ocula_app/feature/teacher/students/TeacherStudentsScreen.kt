package com.example.ocula_app.feature.teacher.students

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ocula_app.core.common.AppError
import com.example.ocula_app.core.common.UiState
import com.example.ocula_app.domain.model.LearningSpaceStudent
import com.example.ocula_app.ui.components.OculaButtonLabelStyle
import com.example.ocula_app.ui.components.OculaSectionStyle
import com.example.ocula_app.ui.components.OculaSolidSheetScreen
import com.example.ocula_app.ui.theme.Error
import com.example.ocula_app.ui.theme.OculaBody
import com.example.ocula_app.ui.theme.OculaCaption
import com.example.ocula_app.ui.theme.OculaRadius
import com.example.ocula_app.ui.theme.OculaTheme
import com.example.ocula_app.ui.theme.Outline
import com.example.ocula_app.ui.theme.PrimaryPressed
import com.example.ocula_app.ui.theme.Surface as SurfaceColor
import com.example.ocula_app.ui.theme.TextSecondary
import com.example.ocula_app.ui.theme.TextPrimary
import androidx.compose.ui.tooling.preview.Preview
import com.example.ocula_app.domain.model.Enrollment
import com.example.ocula_app.domain.model.StudentAccount
import androidx.compose.foundation.layout.fillMaxSize

// Layar T5 Daftar pelajar, mengikuti HTML Stitch code_8ad551.html dan screenshot.

@Composable
fun TeacherStudentsScreen(
    viewModel: TeacherStudentsViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val removingEnrollmentId by viewModel.removingEnrollmentId.collectAsStateWithLifecycle()
    val actionError by viewModel.actionError.collectAsStateWithLifecycle()
    val spaceName by viewModel.spaceName.collectAsStateWithLifecycle()
    var studentToRemove by remember { mutableStateOf<LearningSpaceStudent?>(null) }

    StudentsContent(
        uiState = uiState,
        spaceName = spaceName,
        removingEnrollmentId = removingEnrollmentId,
        actionError = actionError?.let(::formatErrorMessage),
        onBack = onNavigateBack,
        onRetry = viewModel::loadStudents,
        onRemoveClick = { studentToRemove = it },
        modifier = modifier,
    )

    studentToRemove?.let { target ->
        AlertDialog(
            onDismissRequest = { studentToRemove = null },
            shape = OculaRadius.Dialog,
            containerColor = SurfaceColor,
            title = { Text(text = "Keluarkan pelajar?", style = OculaSectionStyle) },
            text = {
                Text(
                    text = "Apakah Anda yakin ingin mengeluarkan ${target.student.displayName} dari ruang belajar ini?",
                    style = OculaBody.copy(color = TextSecondary),
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.removeStudent(target.enrollment.id)
                        studentToRemove = null
                    },
                ) {
                    Text(text = "Keluarkan", style = OculaButtonLabelStyle.copy(color = Error))
                }
            },
            dismissButton = {
                TextButton(onClick = { studentToRemove = null }) {
                    Text(text = "Batal", style = OculaButtonLabelStyle.copy(color = TextSecondary))
                }
            },
        )
    }
}

@Composable
private fun StudentsContent(
    uiState: UiState<List<LearningSpaceStudent>>,
    spaceName: String?,
    removingEnrollmentId: String?,
    actionError: String?,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onRemoveClick: (LearningSpaceStudent) -> Unit,
    modifier: Modifier = Modifier,
) {
    OculaSolidSheetScreen(
        title = "Daftar pelajar",
        onBack = onBack,
        modifier = modifier,
        subtitle = spaceName,
        scrollable = true,
    ) {
        if (actionError != null) {
            Text(text = actionError, style = OculaCaption.copy(color = Error))
        }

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
                    text = "Belum ada pelajar di ruang ini.",
                    style = OculaBody.copy(color = TextSecondary),
                )
            }
            is UiState.Error -> {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = formatErrorMessage(state.error),
                        style = OculaBody.copy(color = Error),
                    )
                    OutlinedButton(onClick = onRetry, shape = RoundedCornerShape(16.dp)) {
                        Text(text = "Coba lagi", style = OculaButtonLabelStyle)
                    }
                }
            }
            is UiState.Content -> {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    state.value.forEach { item ->
                        StudentCard(
                            student = item,
                            isRemoving = removingEnrollmentId == item.enrollment.id,
                            onRemoveClick = { onRemoveClick(item) },
                        )
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun StudentCard(
    student: LearningSpaceStudent,
    isRemoving: Boolean,
    onRemoveClick: () -> Unit,
) {
    val cardShape = RoundedCornerShape(16.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(SurfaceColor)
            .border(1.dp, Outline, cardShape)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = student.student.displayName,
                style = OculaSectionStyle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = student.student.email ?: "Tanpa email",
                style = OculaCaption,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        OutlinedButton(
            onClick = onRemoveClick,
            enabled = !isRemoving,
            shape = RoundedCornerShape(14.dp),
            border = androidx.compose.foundation.BorderStroke(1.5.dp, Error),
            colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                contentColor = Color(0xFFB91C1C),
            ),
        ) {
            if (isRemoving) {
                CircularProgressIndicator(modifier = Modifier.padding(end = 8.dp), strokeWidth = 2.dp)
            }
            Text(text = "Keluarkan", style = OculaButtonLabelStyle)
        }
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

@Preview(name = "T5 Daftar pelajar", showBackground = true)
@Composable
private fun TeacherStudentsPreview() {
    OculaTheme {
        StudentsContent(
            uiState = UiState.Content(
                listOf(
                    LearningSpaceStudent(
                        enrollment = Enrollment("e1", "s1", "a1", null, "ACTIVE", "", null, ""),
                        student = StudentAccount("a1", "STUDENT", "Pelajar 1", null, "ACTIVE", ""),
                    ),
                ),
            ),
            spaceName = "Ruang A",
            removingEnrollmentId = null,
            actionError = null,
            onBack = {},
            onRetry = {},
            onRemoveClick = {},
        )
    }
}
