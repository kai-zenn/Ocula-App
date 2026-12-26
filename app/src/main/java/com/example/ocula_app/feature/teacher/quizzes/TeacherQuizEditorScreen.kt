package com.example.ocula_app.feature.teacher.quizzes

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.ocula_app.domain.model.QuizStatus
import com.example.ocula_app.domain.model.QuizVersionStatus
import com.example.ocula_app.domain.model.TeacherQuizQuestion
import com.example.ocula_app.ui.theme.OculaTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeacherQuizEditorScreen(
    state: TeacherQuizEditorUiState,
    onBackClick: () -> Unit,
    onTitleChanged: (String) -> Unit,
    onDescChanged: (String) -> Unit,
    onSaveQuizMetadata: () -> Unit,
    onUpdateQuizStatus: (QuizStatus) -> Unit,
    onCreateVersionClick: () -> Unit,
    onSelectVersion: (versionId: String) -> Unit,
    onInstructionsChanged: (String) -> Unit,
    onMaxAttemptsChanged: (String) -> Unit,
    onSaveVersionSettings: () -> Unit,
    onQuestionTextChanged: (String) -> Unit,
    onOptionTextChanged: (index: Int, text: String) -> Unit,
    onCorrectOptionSelected: (index: Int) -> Unit,
    onAddQuestionClick: () -> Unit,
    onDeleteQuestionClick: (questionId: String) -> Unit,
    onPublishVersionClick: () -> Unit,
    onRetryClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isEditMode = !state.quizId.isNullOrBlank()
    val isDraft = state.activeVersionStatus == QuizVersionStatus.DRAFT
    val titleText = if (isEditMode) "Kelola Kuis & Versi" else "Buat Kuis Baru"
    val hasDraftVersion = state.versions.any { it.status == QuizVersionStatus.DRAFT }
    val isArchived = state.quiz?.status == QuizStatus.ARCHIVED

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = titleText,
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
            )
        },
        modifier = modifier,
    ) { innerPadding ->
        if (state.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Metadata Kuis
                Text(
                    text = "Informasi Utama Kuis",
                    style = MaterialTheme.typography.titleMedium,
                )

                OutlinedTextField(
                    value = state.titleInput,
                    onValueChange = onTitleChanged,
                    label = { Text("Judul Kuis *") },
                    supportingText = {
                        state.titleError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    },
                    isError = state.titleError != null,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                OutlinedTextField(
                    value = state.descInput,
                    onValueChange = onDescChanged,
                    label = { Text("Deskripsi (opsional)") },
                    minLines = 2,
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                )

                Button(
                    onClick = onSaveQuizMetadata,
                    enabled = !state.isSavingQuiz && state.titleInput.isNotBlank(),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    if (state.isSavingQuiz) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp,
                            modifier = Modifier.padding(end = 8.dp),
                        )
                    }
                    Text(if (isEditMode) "Simpan Informasi Kuis" else "Buat Kuis")
                }

                if (isEditMode && state.quiz != null) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        OutlinedButton(
                            onClick = {
                                onUpdateQuizStatus(if (isArchived) QuizStatus.ACTIVE else QuizStatus.ARCHIVED)
                            },
                            enabled = !state.isSavingQuiz,
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(if (isArchived) "Aktifkan Kuis" else "Arsipkan Kuis")
                        }
                    }
                }

                if (isEditMode) {
                    Spacer(modifier = Modifier.height(8.dp))

                    // Pengelolaan Versi Kuis
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "Versi Kuis (${state.versions.size})",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        OutlinedButton(
                            onClick = onCreateVersionClick,
                            enabled = !state.isCreatingVersion && !hasDraftVersion && !isArchived,
                        ) {
                            if (state.isCreatingVersion) {
                                CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.padding(end = 4.dp))
                            }
                            Text("+ Versi Draft Baru")
                        }
                    }

                    if (state.versions.isNotEmpty()) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                        ) {
                            state.versions.forEach { ver ->
                                FilterChip(
                                    selected = state.activeVersionId == ver.id,
                                    onClick = { onSelectVersion(ver.id) },
                                    label = { Text("v${ver.versionNumber} (${ver.status.name})") },
                                )
                            }
                        }
                    }

                    if (state.activeVersionId != null) {
                        Card(
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(
                                        text = "Editor Versi #${state.activeVersionNumber}",
                                        style = MaterialTheme.typography.titleMedium,
                                    )
                                    Card(
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (isDraft) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.primaryContainer,
                                        ),
                                    ) {
                                        Text(
                                            text = state.activeVersionStatus.name,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            style = MaterialTheme.typography.labelSmall,
                                        )
                                    }
                                }

                                OutlinedTextField(
                                    value = state.instructionsInput,
                                    onValueChange = onInstructionsChanged,
                                    label = { Text("Petunjuk Pengerjaan (opsional)") },
                                    enabled = isDraft,
                                    modifier = Modifier.fillMaxWidth(),
                                )

                                OutlinedTextField(
                                    value = state.maxAttemptsInput,
                                    onValueChange = onMaxAttemptsChanged,
                                    label = { Text("Batas Maksimal Percobaan (max_attempts, kosong = unlimited)") },
                                    enabled = isDraft,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                )

                                if (isDraft) {
                                    Button(
                                        onClick = onSaveVersionSettings,
                                        enabled = !state.isSavingVersion,
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        if (state.isSavingVersion) {
                                            CircularProgressIndicator(
                                                color = MaterialTheme.colorScheme.onPrimary,
                                                strokeWidth = 2.dp,
                                                modifier = Modifier.padding(end = 8.dp),
                                            )
                                        }
                                        Text("Simpan Pengaturan Versi")
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Tambah Soal Pilihan Ganda Baru",
                                        style = MaterialTheme.typography.titleSmall,
                                    )

                                    OutlinedTextField(
                                        value = state.questionTextInput,
                                        onValueChange = onQuestionTextChanged,
                                        label = { Text("Pertanyaan *") },
                                        supportingText = {
                                            state.questionTextError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                                        },
                                        isError = state.questionTextError != null,
                                        minLines = 2,
                                        modifier = Modifier.fillMaxWidth(),
                                    )

                                    Text(
                                        text = "Pilihan Jawaban (pilih radio untuk jawaban benar):",
                                        style = MaterialTheme.typography.labelLarge,
                                    )

                                    state.optionInputs.forEachIndexed { idx, optText ->
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.fillMaxWidth(),
                                        ) {
                                            RadioButton(
                                                selected = state.correctOptionIndex == idx,
                                                onClick = { onCorrectOptionSelected(idx) },
                                            )
                                            OutlinedTextField(
                                                value = optText,
                                                onValueChange = { onOptionTextChanged(idx, it) },
                                                label = { Text("Pilihan ${idx + 1}") },
                                                singleLine = true,
                                                modifier = Modifier.weight(1f),
                                            )
                                        }
                                    }

                                    OutlinedButton(
                                        onClick = onAddQuestionClick,
                                        enabled = !state.isSavingQuestion,
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        if (state.isSavingQuestion) {
                                            CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.padding(end = 4.dp))
                                        }
                                        Text("+ Tambah Soal Ini Ke Versi Draft")
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = "Daftar Soal dalam Versi #${state.activeVersionNumber} (${state.questions.size})",
                                    style = MaterialTheme.typography.titleSmall,
                                )

                                if (state.questions.isEmpty()) {
                                    Text(
                                        text = "Belum ada soal pada versi ini.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                } else {
                                    state.questions.forEachIndexed { index, question ->
                                        QuestionCardItem(
                                            number = index + 1,
                                            question = question,
                                            isDraft = isDraft,
                                            isSavingQuestion = state.isSavingQuestion,
                                            onRemove = { onDeleteQuestionClick(question.id) },
                                        )
                                    }
                                }

                                if (isDraft) {
                                    Button(
                                        onClick = onPublishVersionClick,
                                        enabled = !state.isPublishingVersion && !state.isSavingQuestion && state.questions.isNotEmpty(),
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        if (state.isPublishingVersion) {
                                            CircularProgressIndicator(
                                                color = MaterialTheme.colorScheme.onPrimary,
                                                strokeWidth = 2.dp,
                                                modifier = Modifier.padding(end = 8.dp),
                                            )
                                        }
                                        Text("Publikasikan Versi #${state.activeVersionNumber}")
                                    }
                                }
                            }
                        }
                    }
                }

                if (!state.errorMessage.isNullOrBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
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
            }
        }
    }
}

@Composable
private fun QuestionCardItem(
    number: Int,
    question: TeacherQuizQuestion,
    isDraft: Boolean,
    isSavingQuestion: Boolean,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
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
                    text = "Soal #$number (${question.points} poin)",
                    style = MaterialTheme.typography.titleMedium,
                )
                if (isDraft) {
                    TextButton(
                        onClick = onRemove,
                        enabled = !isSavingQuestion,
                    ) {
                        Text("Hapus", color = MaterialTheme.colorScheme.error)
                    }
                }
            }

            Text(
                text = question.promptText,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
            )

            question.options.forEachIndexed { idx, option ->
                val isCorrect = option.isCorrect
                Text(
                    text = "${idx + 1}. ${option.contentText}${if (isCorrect) " (Jawaban Benar)" else ""}",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isCorrect) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                    fontWeight = if (isCorrect) FontWeight.Bold else FontWeight.Normal,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TeacherQuizEditorScreenPreview() {
    OculaTheme {
        TeacherQuizEditorScreen(
            state = TeacherQuizEditorUiState(
                isLoading = false,
                titleInput = "Kuis Aljabar",
                descInput = "Kuis pilihan ganda",
            ),
            onBackClick = {},
            onTitleChanged = {},
            onDescChanged = {},
            onSaveQuizMetadata = {},
            onUpdateQuizStatus = {},
            onCreateVersionClick = {},
            onSelectVersion = {},
            onInstructionsChanged = {},
            onMaxAttemptsChanged = {},
            onSaveVersionSettings = {},
            onQuestionTextChanged = {},
            onOptionTextChanged = { _, _ -> },
            onCorrectOptionSelected = {},
            onAddQuestionClick = {},
            onDeleteQuestionClick = {},
            onPublishVersionClick = {},
            onRetryClick = {},
        )
    }
}
