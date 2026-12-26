package com.example.ocula_app.feature.student.subjects

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ocula_app.R
import com.example.ocula_app.feature.student.common.subjectIllustrationRes
import com.example.ocula_app.feature.student.common.subjectTint
import com.example.ocula_app.ui.components.OculaEmptyState
import com.example.ocula_app.ui.components.OculaListCard
import com.example.ocula_app.ui.components.OculaStatusChip
import com.example.ocula_app.ui.components.OculaTopAppBar
import com.example.ocula_app.ui.theme.Background
import com.example.ocula_app.ui.theme.Manrope
import com.example.ocula_app.ui.theme.PlusJakartaSans
import com.example.ocula_app.ui.theme.PrimaryPressed
import com.example.ocula_app.ui.theme.TextPrimary
import com.example.ocula_app.ui.theme.TextSecondary
import androidx.compose.foundation.layout.Spacer
import com.example.ocula_app.feature.student.room.RoomSubjectsScreen
import com.example.ocula_app.feature.student.room.RoomTab
import com.example.ocula_app.feature.student.room.RoomSubjectUi
import com.example.ocula_app.feature.student.room.RoomQuizUi
import com.example.ocula_app.feature.student.room.RoomAccent2Soft
import com.example.ocula_app.feature.student.room.RoomAccent3Soft
import com.example.ocula_app.feature.student.room.RoomAccent5Soft
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.ui.tooling.preview.Preview
import com.example.ocula_app.domain.model.ContentStatus
import com.example.ocula_app.domain.model.Subject
import com.example.ocula_app.ui.theme.OculaTheme

/**
 * Layar detail ruang belajar: tiga tab navigasi (Materi, Kuis, Pengumuman) di bawah app bar.
 * Tab aktif ditandai dengan indikator garis bawah.
 */
@Composable
fun StudentSubjectsScreen(
    uiState: StudentSubjectsUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onSelectTab: (StudentRoomTab) -> Unit,
    onOpenSubject: (subjectId: String) -> Unit,
    onOpenQuiz: (quizId: String, publishedVersionId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier) {
        RoomSubjectsScreen(
            roomName = if (uiState.spaceName.isBlank()) "Ruang belajar" else "Ruang ${uiState.spaceName}",
            teacherName = "Pengajar",
            selectedTab = when (uiState.selectedTab) {
                StudentRoomTab.MATERI -> RoomTab.MATERI
                StudentRoomTab.KUIS -> RoomTab.KUIS
                StudentRoomTab.PENGUMUMAN -> RoomTab.PENGUMUMAN
            },
            subjects = uiState.subjects.map { subject ->
                val tint = subjectTint(subject.title)
                RoomSubjectUi(
                    id = subject.id,
                    name = subject.title,
                    topicCount = 1,
                    quizCount = 1,
                    panelColor = tint.soft,
                    illustrationRes = subjectIllustrationRes(subject.title),
                )
            },
            quizzes = uiState.quizItems.map { item ->
                RoomQuizUi(
                    id = item.quizId,
                    title = item.title,
                    subjectName = "${item.subjectTitle} · ${item.topicTitle}",
                    questionCount = 5,
                    statusText = if (item.isDone) item.scoreText ?: "Selesai" else "Belum dikerjakan",
                    isDone = item.isDone,
                )
            },
            onBack = onBack,
            onTabSelected = { tab ->
                onSelectTab(
                    when (tab) {
                        RoomTab.MATERI -> StudentRoomTab.MATERI
                        RoomTab.KUIS -> StudentRoomTab.KUIS
                        RoomTab.PENGUMUMAN -> StudentRoomTab.PENGUMUMAN
                    }
                )
            },
            onSubjectClick = onOpenSubject,
            onQuizClick = { quizId ->
                val item = uiState.quizItems.firstOrNull { it.quizId == quizId }
                if (item != null) {
                    onOpenQuiz(quizId, item.publishedVersionId)
                }
            },
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun StudentSubjectsScreenPreview() {
    OculaTheme {
        StudentSubjectsScreen(
            uiState = StudentSubjectsUiState(
                spaceName = "Matematika Kelas 10",
                selectedTab = StudentRoomTab.MATERI,
                subjects = listOf(
                    Subject(
                        id = "sub1",
                        learningSpaceId = "s1",
                        title = "Aljabar Dasar",
                        description = "Persamaan dan Pertidaksamaan",
                        status = ContentStatus.ACTIVE,
                        position = 1,
                        createdAt = "",
                        updatedAt = "",
                    ),
                    Subject(
                        id = "sub2",
                        learningSpaceId = "s1",
                        title = "Trigonometri",
                        description = "Sinus, Cosinus, Tangen",
                        status = ContentStatus.ACTIVE,
                        position = 2,
                        createdAt = "",
                        updatedAt = "",
                    ),
                ),
            ),
            onBack = {},
            onRetry = {},
            onSelectTab = {},
            onOpenSubject = {},
            onOpenQuiz = { _, _ -> },
        )
    }
}
