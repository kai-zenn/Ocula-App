package com.example.ocula_app.feature.student.room

import androidx.compose.foundation.Image
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.ocula_app.R
import com.example.ocula_app.core.gaze.ui.gazeTarget

/**
 * Layar detail ruang belajar dengan tiga tab navigasi (Materi, Kuis, Pengumuman).
 * Komponen tanpa state (stateless): tab terpilih dan daftar data diatur oleh pemanggil.
 */
@Composable
internal fun RoomSubjectsScreen(
    roomName: String,
    teacherName: String,
    selectedTab: RoomTab,
    subjects: List<RoomSubjectUi>,
    quizzes: List<RoomQuizUi>,
    onBack: () -> Unit,
    onTabSelected: (RoomTab) -> Unit,
    onSubjectClick: (String) -> Unit,
    onQuizClick: (String) -> Unit,
) {
    RoomSheetScaffold(
        header = {
            RoomSolidHeader(
                title = roomName,
                subtitle = teacherName,
                onBack = onBack,
            )
        },
    ) {
        RoomTabRow(
            selected = selectedTab,
            onSelect = onTabSelected,
        )
        when (selectedTab) {
            RoomTab.MATERI -> {
                if (subjects.isEmpty()) {
                    RoomEmptyState(
                        title = "Belum ada mata pelajaran",
                        body = "Pengajar akan menambahkan mata pelajaran di ruang ini.",
                        illustration = R.drawable.empty_s2_materi,
                        modifier = Modifier.weight(1f),
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        items(subjects, key = { it.id }) { subject ->
                            RoomSubjectCard(
                                subject = subject,
                                onClick = { onSubjectClick(subject.id) },
                            )
                        }
                    }
                }
            }
            RoomTab.KUIS -> {
                if (quizzes.isEmpty()) {
                    RoomEmptyState(
                        title = "Belum ada kuis",
                        body = "Kuis dari pengajar akan muncul di sini.",
                        illustration = R.drawable.empty_s2_kuis,
                        modifier = Modifier.weight(1f),
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        items(quizzes, key = { it.id }) { quiz ->
                            RoomQuizRow(
                                quiz = quiz,
                                onClick = { onQuizClick(quiz.id) },
                            )
                        }
                    }
                }
            }
            RoomTab.PENGUMUMAN -> {
                RoomEmptyState(
                    title = "Belum ada pengumuman",
                    body = "Pengumuman dari pengajar akan muncul di sini.",
                    illustration = R.drawable.empty_s2_pengumuman,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun RoomSubjectCard(
    subject: RoomSubjectUi,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().gazeTarget { onClick() },
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(1.dp, RoomOutline),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(96.dp)
                    .background(subject.panelColor),
                contentAlignment = Alignment.CenterEnd,
            ) {
                Image(
                    painter = painterResource(subject.illustrationRes),
                    contentDescription = null,
                    modifier = Modifier
                        .padding(end = 16.dp)
                        .size(72.dp),
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = subject.name,
                        style = RoomSectionStyle,
                        color = RoomTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${subject.topicCount} topik · ${subject.quizCount} kuis",
                        style = RoomCaptionStyle,
                        color = RoomTextSecondary,
                    )
                }
                Icon(
                    imageVector = Icons.Filled.ChevronRight,
                    contentDescription = null,
                    tint = RoomTextSecondary,
                )
            }
        }
    }
}

@Composable
private fun RoomQuizRow(
    quiz: RoomQuizUi,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().gazeTarget { onClick() },
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(1.dp, RoomOutline),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = quiz.title,
                style = RoomSectionStyle,
                color = RoomTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${quiz.subjectName} · ${quiz.questionCount} soal",
                    style = RoomCaptionStyle,
                    color = RoomTextSecondary,
                )
                Text(
                    text = quiz.statusText,
                    style = RoomCaptionStyle,
                    color = if (quiz.isDone) RoomPrimaryPressed else RoomTextSecondary,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun RoomSubjectsScreenMateriPreview() {
    RoomSubjectsScreen(
        roomName = "Matematika Kelas 10",
        teacherName = "Bapak Budi",
        selectedTab = RoomTab.MATERI,
        subjects = listOf(
            RoomSubjectUi(
                id = "1",
                name = "Aljabar",
                topicCount = 4,
                quizCount = 2,
                panelColor = RoomAccent2Soft,
                illustrationRes = R.drawable.ill_mapel_matematika
            )
        ),
        quizzes = emptyList(),
        onBack = {},
        onTabSelected = {},
        onSubjectClick = {},
        onQuizClick = {}
    )
}

@Preview(showBackground = true)
@Composable
private fun RoomSubjectsScreenMateriEmptyPreview() {
    RoomSubjectsScreen(
        roomName = "Matematika Kelas 10",
        teacherName = "Bapak Budi",
        selectedTab = RoomTab.MATERI,
        subjects = emptyList(),
        quizzes = emptyList(),
        onBack = {},
        onTabSelected = {},
        onSubjectClick = {},
        onQuizClick = {}
    )
}

@Preview(showBackground = true)
@Composable
private fun RoomSubjectsScreenKuisEmptyPreview() {
    RoomSubjectsScreen(
        roomName = "Matematika Kelas 10",
        teacherName = "Bapak Budi",
        selectedTab = RoomTab.KUIS,
        subjects = emptyList(),
        quizzes = emptyList(),
        onBack = {},
        onTabSelected = {},
        onSubjectClick = {},
        onQuizClick = {}
    )
}

@Preview(showBackground = true)
@Composable
private fun RoomSubjectsScreenKuisPreview() {
    RoomSubjectsScreen(
        roomName = "Matematika Kelas 10",
        teacherName = "Bapak Budi",
        selectedTab = RoomTab.KUIS,
        subjects = emptyList(),
        quizzes = listOf(
            RoomQuizUi(
                id = "q1",
                title = "Kuis Aljabar Dasar",
                subjectName = "Aljabar · Topik 1",
                questionCount = 10,
                statusText = "Selesai",
                isDone = true
            )
        ),
        onBack = {},
        onTabSelected = {},
        onSubjectClick = {},
        onQuizClick = {}
    )
}

@Preview(showBackground = true)
@Composable
private fun RoomSubjectsScreenPengumumanPreview() {
    RoomSubjectsScreen(
        roomName = "Matematika Kelas 10",
        teacherName = "Bapak Budi",
        selectedTab = RoomTab.PENGUMUMAN,
        subjects = emptyList(),
        quizzes = emptyList(),
        onBack = {},
        onTabSelected = {},
        onSubjectClick = {},
        onQuizClick = {}
    )
}
