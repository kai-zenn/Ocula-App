package com.example.ocula_app.feature.teacher.subjects

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.ocula_app.domain.model.ContentStatus
import com.example.ocula_app.domain.model.Material
import com.example.ocula_app.domain.model.Quiz
import com.example.ocula_app.domain.model.Subject
import com.example.ocula_app.domain.model.Topic
import com.example.ocula_app.ui.theme.OculaTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeacherSubjectsScreen(
    state: TeacherSubjectsUiState,
    onBackClick: () -> Unit,
    onAddSubjectClick: () -> Unit,
    onEditSubjectClick: (Subject) -> Unit,
    onToggleSubjectArchive: (Subject) -> Unit,
    onDismissSubjectDialog: () -> Unit,
    onSubjectTitleChanged: (String) -> Unit,
    onSubjectDescChanged: (String) -> Unit,
    onSubmitSubject: () -> Unit,
    onAddTopicClick: (subjectId: String) -> Unit,
    onEditTopicClick: (Topic) -> Unit,
    onToggleTopicArchive: (Topic) -> Unit,
    onDismissTopicDialog: () -> Unit,
    onTopicTitleChanged: (String) -> Unit,
    onTopicDescChanged: (String) -> Unit,
    onSubmitTopic: () -> Unit,
    onMaterialClick: (topicId: String, materialId: String?) -> Unit,
    onQuizClick: (topicId: String, quizId: String?) -> Unit,
    onRetryClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Mata Pelajaran & Topik",
                        modifier = Modifier.semantics { heading() },
                    )
                },
                navigationIcon = {
                    TextButton(
                        onClick = onBackClick,
                        modifier = Modifier.semantics { contentDescription = "Kembali" },
                    ) {
                        Text("Kembali")
                    }
                },
                actions = {
                    TextButton(
                        onClick = onAddSubjectClick,
                        modifier = Modifier.semantics { contentDescription = "Tambah Mata Pelajaran" },
                    ) {
                        Text("+ Mapel")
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
                .padding(horizontal = 16.dp),
        ) {
            if (!state.errorMessage.isNullOrBlank()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                ) {
                    Text(
                        text = state.errorMessage,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = onRetryClick) {
                        Text("Coba Lagi")
                    }
                }
            }

            when {
                state.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator()
                    }
                }
                state.subjects.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Belum ada mata pelajaran.")
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(onClick = onAddSubjectClick) {
                                Text("Buat Mata Pelajaran")
                            }
                        }
                    }
                }
                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(vertical = 8.dp),
                    ) {
                        items(state.subjects, key = { it.id }) { subject ->
                            SubjectCard(
                                subject = subject,
                                topics = state.topicsMap[subject.id] ?: emptyList(),
                                materialsMap = state.materialsMap,
                                quizzesMap = state.quizzesMap,
                                onEditSubjectClick = { onEditSubjectClick(subject) },
                                onToggleSubjectArchive = { onToggleSubjectArchive(subject) },
                                onAddTopicClick = { onAddTopicClick(subject.id) },
                                onEditTopicClick = onEditTopicClick,
                                onToggleTopicArchive = onToggleTopicArchive,
                                onMaterialClick = onMaterialClick,
                                onQuizClick = onQuizClick,
                            )
                        }
                    }
                }
            }
        }
    }

    // Dialog Create/Edit Subject
    if (state.showCreateSubjectDialog) {
        val isEdit = state.editingSubject != null
        AlertDialog(
            onDismissRequest = onDismissSubjectDialog,
            title = { Text(if (isEdit) "Edit Mata Pelajaran" else "Buat Mata Pelajaran") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = state.subjectTitleInput,
                        onValueChange = onSubjectTitleChanged,
                        label = { Text("Judul Mata Pelajaran *") },
                        supportingText = {
                            state.subjectTitleError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                        },
                        isError = state.subjectTitleError != null,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = state.subjectDescInput,
                        onValueChange = onSubjectDescChanged,
                        label = { Text("Deskripsi (opsional)") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = onSubmitSubject,
                    enabled = !state.isSavingSubject,
                ) {
                    if (state.isSavingSubject) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp,
                            modifier = Modifier.padding(end = 8.dp),
                        )
                    }
                    Text("Simpan")
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissSubjectDialog) {
                    Text("Batal")
                }
            },
        )
    }

    // Dialog Create/Edit Topic
    if (state.showCreateTopicSubjectId != null) {
        val isEdit = state.editingTopic != null
        AlertDialog(
            onDismissRequest = onDismissTopicDialog,
            title = { Text(if (isEdit) "Edit Topik" else "Buat Topik Baru") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = state.topicTitleInput,
                        onValueChange = onTopicTitleChanged,
                        label = { Text("Judul Topik *") },
                        supportingText = {
                            state.topicTitleError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                        },
                        isError = state.topicTitleError != null,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = state.topicDescInput,
                        onValueChange = onTopicDescChanged,
                        label = { Text("Deskripsi (opsional)") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = onSubmitTopic,
                    enabled = !state.isSavingTopic,
                ) {
                    if (state.isSavingTopic) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp,
                            modifier = Modifier.padding(end = 8.dp),
                        )
                    }
                    Text("Simpan")
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissTopicDialog) {
                    Text("Batal")
                }
            },
        )
    }
}

@Composable
private fun SubjectCard(
    subject: Subject,
    topics: List<Topic>,
    materialsMap: Map<String, List<Material>>,
    quizzesMap: Map<String, List<Quiz>>,
    onEditSubjectClick: () -> Unit,
    onToggleSubjectArchive: () -> Unit,
    onAddTopicClick: () -> Unit,
    onEditTopicClick: (Topic) -> Unit,
    onToggleTopicArchive: (Topic) -> Unit,
    onMaterialClick: (topicId: String, materialId: String?) -> Unit,
    onQuizClick: (topicId: String, quizId: String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isArchived = subject.status == ContentStatus.ARCHIVED

    Card(
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isArchived) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface,
        ),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = subject.title + if (isArchived) " (Arsip)" else "",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f),
                )
                Row {
                    TextButton(onClick = onEditSubjectClick) {
                        Text("Edit")
                    }
                    TextButton(onClick = onToggleSubjectArchive) {
                        Text(if (isArchived) "Aktifkan" else "Arsipkan")
                    }
                }
            }

            if (!subject.description.isNullOrBlank()) {
                Text(
                    text = subject.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "Topik Pembelajaran:",
                    style = MaterialTheme.typography.titleSmall,
                )
                TextButton(onClick = onAddTopicClick) {
                    Text("+ Topik Baru")
                }
            }

            if (topics.isEmpty()) {
                Text(
                    text = "Belum ada topik pada mata pelajaran ini.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                topics.forEach { topic ->
                    TopicItemRow(
                        topic = topic,
                        materials = materialsMap[topic.id] ?: emptyList(),
                        quizzes = quizzesMap[topic.id] ?: emptyList(),
                        onEditTopicClick = { onEditTopicClick(topic) },
                        onToggleTopicArchive = { onToggleTopicArchive(topic) },
                        onMaterialClick = { materialId -> onMaterialClick(topic.id, materialId) },
                        onQuizClick = { quizId -> onQuizClick(topic.id, quizId) },
                    )
                }
            }
        }
    }
}

@Composable
private fun TopicItemRow(
    topic: Topic,
    materials: List<Material>,
    quizzes: List<Quiz>,
    onEditTopicClick: () -> Unit,
    onToggleTopicArchive: () -> Unit,
    onMaterialClick: (materialId: String?) -> Unit,
    onQuizClick: (quizId: String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isArchived = topic.status == ContentStatus.ARCHIVED

    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (isArchived) MaterialTheme.colorScheme.outlineVariant else MaterialTheme.colorScheme.surfaceVariant,
        ),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = topic.title + if (isArchived) " (Arsip)" else "",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                )
                Row {
                    TextButton(onClick = onEditTopicClick) { Text("Edit") }
                    TextButton(onClick = onToggleTopicArchive) { Text(if (isArchived) "Aktifkan" else "Arsip") }
                }
            }

            if (!topic.description.isNullOrBlank()) {
                Text(
                    text = topic.description,
                    style = MaterialTheme.typography.bodySmall,
                )
            }

            // List of Materials
            Text(text = "Materi:", style = MaterialTheme.typography.labelMedium)
            if (materials.isEmpty()) {
                Text(text = "- Belum ada materi", style = MaterialTheme.typography.bodySmall)
            } else {
                materials.forEach { mat ->
                    OutlinedButton(onClick = { onMaterialClick(mat.id) }) {
                        Text("${mat.title} (${mat.publicationStatus.name})")
                    }
                }
            }

            // List of Quizzes
            Text(text = "Kuis:", style = MaterialTheme.typography.labelMedium)
            if (quizzes.isEmpty()) {
                Text(text = "- Belum ada kuis", style = MaterialTheme.typography.bodySmall)
            } else {
                quizzes.forEach { quiz ->
                    OutlinedButton(onClick = { onQuizClick(quiz.id) }) {
                        Text("${quiz.title} (${quiz.status.name})")
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            ) {
                Button(onClick = { onMaterialClick(null) }) {
                    Text("+ Buat Materi")
                }
                Button(onClick = { onQuizClick(null) }) {
                    Text("+ Buat Kuis")
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TeacherSubjectsScreenPreview() {
    OculaTheme {
        TeacherSubjectsScreen(
            state = TeacherSubjectsUiState(
                isLoading = false,
                subjects = listOf(
                    Subject(
                        id = "sub1",
                        learningSpaceId = "s1",
                        title = "Matematika Wajib",
                        description = "Materi Kelas 10",
                        status = ContentStatus.ACTIVE,
                        position = 1,
                        createdAt = "",
                        updatedAt = "",
                    ),
                ),
            ),
            onBackClick = {},
            onAddSubjectClick = {},
            onEditSubjectClick = {},
            onToggleSubjectArchive = {},
            onDismissSubjectDialog = {},
            onSubjectTitleChanged = {},
            onSubjectDescChanged = {},
            onSubmitSubject = {},
            onAddTopicClick = {},
            onEditTopicClick = {},
            onToggleTopicArchive = {},
            onDismissTopicDialog = {},
            onTopicTitleChanged = {},
            onTopicDescChanged = {},
            onSubmitTopic = {},
            onMaterialClick = { _, _ -> },
            onQuizClick = { _, _ -> },
            onRetryClick = {},
        )
    }
}
