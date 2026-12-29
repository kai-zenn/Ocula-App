package com.example.ocula_app.feature.student.topics

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ocula_app.R
import com.example.ocula_app.feature.student.room.RoomBodyStyle
import com.example.ocula_app.feature.student.room.RoomCaptionStyle
import com.example.ocula_app.feature.student.room.RoomEmptyState
import com.example.ocula_app.feature.student.room.RoomLabelStyle
import com.example.ocula_app.feature.student.room.RoomLexend
import com.example.ocula_app.feature.student.room.RoomOutline
import com.example.ocula_app.feature.student.room.RoomPrimary
import com.example.ocula_app.feature.student.room.RoomPrimaryButton
import com.example.ocula_app.feature.student.room.RoomPrimaryPressed
import com.example.ocula_app.feature.student.room.RoomSectionStyle
import com.example.ocula_app.feature.student.room.RoomSheetScaffold
import com.example.ocula_app.feature.student.room.RoomSolidHeader
import com.example.ocula_app.feature.student.room.RoomTextPrimary
import com.example.ocula_app.feature.student.room.RoomTextSecondary
import com.example.ocula_app.core.gaze.ui.gazeTarget

private val TopicNumberStyle = TextStyle(
    fontFamily = RoomLexend,
    fontWeight = FontWeight.SemiBold,
    fontSize = 28.sp,
    lineHeight = 34.sp,
)

/**
 * Layar mata pelajaran: daftar topik beserta materi dan kuisnya.
 */
@Composable
fun StudentTopicsScreen(
    uiState: StudentTopicsUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onOpenMaterial: (materialId: String) -> Unit,
    onOpenQuiz: (quizId: String, publishedVersionId: String, title: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize()) {
        RoomSheetScaffold(
            header = {
                RoomSolidHeader(
                    title = uiState.subjectTitle.ifBlank { "Mata pelajaran" },
                    onBack = onBack,
                )
            },
            sheetContent = {
                val error = uiState.errorMessage
                when {
                    uiState.isLoading && uiState.sections.isEmpty() -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = RoomPrimary)
                        }
                    }

                    uiState.sections.isEmpty() && error != null -> {
                        RoomEmptyState(
                            title = "Topik belum bisa dimuat",
                            body = error,
                            modifier = Modifier.weight(1f),
                        )
                        RoomPrimaryButton(
                            text = "Coba lagi",
                            onClick = onRetry,
                            modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 24.dp),
                        )
                    }

                    uiState.sections.isEmpty() -> {
                        RoomEmptyState(
                            title = "Belum ada topik",
                            body = "Topik akan muncul setelah pengajar menambahkannya.",
                            illustration = R.drawable.empty_s3_topik,
                            modifier = Modifier.weight(1f),
                        )
                    }

                    else -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .verticalScroll(rememberScrollState())
                                .padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 32.dp),
                            verticalArrangement = Arrangement.spacedBy(28.dp),
                        ) {
                            uiState.sections.forEachIndexed { index, section ->
                                TopicBlock(
                                    number = index + 1,
                                    section = section,
                                    onOpenMaterial = onOpenMaterial,
                                    onOpenQuiz = onOpenQuiz,
                                )
                            }
                        }
                    }
                }
            },
        )
    }
}

@Composable
private fun TopicBlock(
    number: Int,
    section: TopicSection,
    onOpenMaterial: (String) -> Unit,
    onOpenQuiz: (String, String, String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = number.toString(),
                style = TopicNumberStyle,
                color = RoomPrimaryPressed,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = section.title,
                    style = RoomSectionStyle,
                    color = RoomTextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = topicSummary(section),
                    style = RoomBodyStyle,
                    color = RoomTextSecondary,
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            section.materials.forEach { row ->
                val status = when {
                    row.isCompleted -> "Selesai"
                    row.isStarted -> "Sedang dibaca"
                    else -> "Belum dibuka"
                }
                TopicItemCard(
                    title = row.title,
                    caption = "Materi · $status",
                    onClick = { onOpenMaterial(row.materialId) },
                )
            }

            section.quizzes.forEach { row ->
                val status = if (row.isDone) row.scoreText ?: "Selesai" else "Belum dikerjakan"
                TopicItemCard(
                    title = row.title,
                    caption = "Kuis · $status",
                    onClick = { onOpenQuiz(row.quizId, row.publishedVersionId, row.title) },
                )
            }
        }
    }
}

private fun topicSummary(section: TopicSection): String {
    val parts = buildList {
        if (section.materials.isNotEmpty()) add("${section.materials.size} materi")
        if (section.quizzes.isNotEmpty()) add("${section.quizzes.size} kuis")
    }
    return if (parts.isEmpty()) "Belum ada materi atau kuis" else parts.joinToString(" · ")
}

@Composable
private fun TopicItemCard(
    title: String,
    caption: String,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 72.dp)
            .border(1.dp, RoomOutline, shape)
            .clip(shape)
            .gazeTarget { onClick() }
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = title,
                style = RoomLabelStyle,
                color = RoomTextPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = caption,
                style = RoomCaptionStyle,
                color = RoomTextSecondary,
            )
        }
        Icon(
            imageVector = Icons.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = RoomTextSecondary,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun StudentTopicsScreenPreview() {
    StudentTopicsScreen(
        uiState = StudentTopicsUiState(
            subjectTitle = "Aljabar",
            sections = listOf(
                TopicSection(
                    topicId = "t1",
                    title = "Operasi Bentuk Aljabar",
                    materials = listOf(
                        TopicMaterialRow(
                            materialId = "m1",
                            title = "Pengenalan Variabel dan Koefisien",
                            isCompleted = true,
                            isStarted = true,
                        ),
                        TopicMaterialRow(
                            materialId = "m2",
                            title = "Penjumlahan dan Pengurangan Aljabar",
                            isCompleted = false,
                            isStarted = true,
                        ),
                    ),
                    quizzes = listOf(
                        TopicQuizRow(
                            quizId = "q1",
                            publishedVersionId = "v1",
                            title = "Kuis Operasi Aljabar Dasar",
                            isDone = false,
                            scoreText = null,
                        ),
                    ),
                ),
            ),
        ),
        onBack = {},
        onRetry = {},
        onOpenMaterial = {},
        onOpenQuiz = { _, _, _ -> },
    )
}
