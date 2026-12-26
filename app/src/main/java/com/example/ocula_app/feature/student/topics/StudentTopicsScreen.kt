package com.example.ocula_app.feature.student.topics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ocula_app.R
import com.example.ocula_app.ui.components.OculaEmptyState
import com.example.ocula_app.ui.components.OculaListCard
import com.example.ocula_app.ui.components.OculaStatusChip
import com.example.ocula_app.ui.components.OculaTopAppBar
import com.example.ocula_app.ui.theme.Background
import com.example.ocula_app.ui.theme.Manrope
import com.example.ocula_app.ui.theme.PlusJakartaSans
import com.example.ocula_app.ui.theme.TextPrimary
import com.example.ocula_app.ui.theme.TextSecondary

/**
 * Layar mata pelajaran: daftar topik dengan materi dan kuis di dalamnya.
 */
@Composable
fun StudentTopicsScreen(
    uiState: StudentTopicsUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onOpenMaterial: (materialId: String) -> Unit,
    onOpenQuiz: (quizId: String, publishedVersionId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        containerColor = Background,
        topBar = {
            OculaTopAppBar(
                title = uiState.subjectTitle.ifBlank { "Mata pelajaran" },
                onBackClick = onBack,
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            val error = uiState.errorMessage
            when {
                uiState.isLoading && uiState.sections.isEmpty() -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }

                uiState.sections.isEmpty() && error != null -> {
                    OculaEmptyState(
                        illustration = R.drawable.ill_materi,
                        title = "Topik belum bisa dimuat",
                        body = error,
                        actionLabel = "Coba lagi",
                        onAction = onRetry,
                        modifier = Modifier.align(Alignment.Center),
                    )
                }

                uiState.sections.isEmpty() -> {
                    OculaEmptyState(
                        illustration = R.drawable.ill_materi,
                        title = "Belum ada topik",
                        body = "Topik untuk mata pelajaran ini belum dibuat pengajar.",
                        modifier = Modifier.align(Alignment.Center),
                    )
                }

                else -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp, vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(24.dp),
                    ) {
                        uiState.sections.forEach { section ->
                            TopicBlock(
                                section = section,
                                onOpenMaterial = onOpenMaterial,
                                onOpenQuiz = onOpenQuiz,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TopicBlock(
    section: TopicSection,
    onOpenMaterial: (String) -> Unit,
    onOpenQuiz: (String, String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = section.title,
            fontFamily = PlusJakartaSans,
            fontWeight = FontWeight.SemiBold,
            fontSize = 18.sp,
            lineHeight = 24.sp,
            color = TextPrimary,
        )

        if (section.materials.isEmpty() && section.quizzes.isEmpty()) {
            Text(
                text = "Belum ada materi atau kuis di topik ini.",
                fontFamily = Manrope,
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp,
                lineHeight = 22.sp,
                color = TextSecondary,
            )
        }

        section.materials.forEach { row ->
            OculaListCard(
                title = row.title,
                onClick = { onOpenMaterial(row.materialId) },
                trailing = {
                    OculaStatusChip(
                        text = when {
                            row.isCompleted -> "Selesai"
                            row.isStarted -> "Sedang dibaca"
                            else -> "Belum dibuka"
                        },
                        done = row.isCompleted,
                    )
                },
            )
        }

        section.quizzes.forEach { row ->
            OculaListCard(
                title = row.title,
                subtitle = "Kuis",
                onClick = { onOpenQuiz(row.quizId, row.publishedVersionId) },
                trailing = {
                    OculaStatusChip(
                        text = if (row.isDone) row.scoreText ?: "Selesai" else "Belum dikerjakan",
                        done = row.isDone,
                    )
                },
            )
        }
    }
}
