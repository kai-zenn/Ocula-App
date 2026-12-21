package com.example.ocula_app.feature.student.subjects

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.ocula_app.domain.model.MaterialProgressStatus

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentSubjectsScreen(
    uiState: StudentSubjectsUiState,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onSelectSubject: (String) -> Unit,
    onSelectTopic: (String) -> Unit,
    onOpenMaterial: (String) -> Unit,
    onOpenQuiz: (quizId: String, publishedVersionId: String) -> Unit,
    onDismissError: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Mata Pelajaran",
                        modifier = Modifier.semantics { heading() },
                    )
                },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("Kembali")
                    }
                },
                actions = {
                    TextButton(onClick = onRefresh) {
                        Text("Segarkan")
                    }
                },
            )
        },
        modifier = modifier,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
        ) {
            // General Error
            if (uiState.errorMessage != null) {
                Text(text = "Error: ${uiState.errorMessage}")
                Row {
                    TextButton(onClick = onDismissError) {
                        Text("Tutup")
                    }
                    TextButton(onClick = onRefresh) {
                        Text("Coba Lagi")
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Subjects Section
            Text(
                text = "Daftar Mata Pelajaran",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.semantics { heading() },
            )
            Spacer(modifier = Modifier.height(8.dp))

            if (uiState.isLoadingSubjects) {
                Text(text = "Memuat mata pelajaran...")
            } else if (uiState.subjects.isEmpty()) {
                Text(text = "Belum ada mata pelajaran di ruang belajar ini.")
            } else {
                uiState.subjects.forEach { subject ->
                    val isSelected = subject.id == uiState.selectedSubjectId
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    ) {
                        val label = if (isSelected) "[Terpilih] ${subject.title}" else subject.title
                        if (isSelected) {
                            Button(onClick = { onSelectSubject(subject.id) }) {
                                Text(label)
                            }
                        } else {
                            OutlinedButton(onClick = { onSelectSubject(subject.id) }) {
                                Text(label)
                            }
                        }
                    }
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

            // Topics Section
            if (uiState.selectedSubjectId != null) {
                Text(
                    text = "Daftar Topik",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.semantics { heading() },
                )
                Spacer(modifier = Modifier.height(8.dp))

                if (uiState.topicErrorMessage != null) {
                    Text(text = "Error topik: ${uiState.topicErrorMessage}")
                    TextButton(onClick = onDismissError) {
                        Text("Tutup")
                    }
                }

                if (uiState.isLoadingTopics) {
                    Text(text = "Memuat topik...")
                } else if (uiState.topics.isEmpty()) {
                    Text(text = "Belum ada topik pada mata pelajaran ini.")
                } else {
                    uiState.topics.forEach { topic ->
                        val isSelected = topic.id == uiState.selectedTopicId
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        ) {
                            val label = if (isSelected) "[Terpilih] ${topic.title}" else topic.title
                            if (isSelected) {
                                Button(onClick = { onSelectTopic(topic.id) }) {
                                    Text(label)
                                }
                            } else {
                                OutlinedButton(onClick = { onSelectTopic(topic.id) }) {
                                    Text(label)
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

                // Content Section (Materials & Quizzes)
                if (uiState.selectedTopicId != null) {
                    if (uiState.isLoadingTopicContent) {
                        Text(text = "Memuat materi dan kuis...")
                    } else {
                        // Materials
                        Text(
                            text = "Materi",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.semantics { heading() },
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        if (uiState.materials.isEmpty()) {
                            Text(text = "Belum ada materi.")
                        } else {
                            uiState.materials.forEach { material ->
                                val status = uiState.materialStatusById[material.id]
                                val statusText = when (status) {
                                    MaterialProgressStatus.COMPLETED -> "Selesai"
                                    MaterialProgressStatus.IN_PROGRESS -> "Sedang Dipelajari"
                                    null -> "Belum Dimulai"
                                }
                                Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                                    Text(text = "${material.title} - Status: $statusText")
                                    Button(onClick = { onOpenMaterial(material.id) }) {
                                        Text("Buka Materi")
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Quizzes
                        Text(
                            text = "Kuis",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.semantics { heading() },
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        if (uiState.quizzes.isEmpty()) {
                            Text(text = "Belum ada kuis.")
                        } else {
                            uiState.quizzes.forEach { quiz ->
                                Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                                    Text(text = "${quiz.title} (Versi ${quiz.versionNumber})")
                                    Button(onClick = { onOpenQuiz(quiz.id, quiz.publishedVersionId) }) {
                                        Text("Buka Kuis")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
