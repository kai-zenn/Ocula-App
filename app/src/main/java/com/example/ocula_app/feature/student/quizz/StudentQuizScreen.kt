package com.example.ocula_app.feature.student.quizz

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentQuizScreen(
    uiState: StudentQuizUiState,
    onBack: () -> Unit,
    onRetryLoad: () -> Unit,
    onStartAttempt: () -> Unit,
    onSelectOption: (questionId: String, optionId: String) -> Unit,
    onSubmitAttempt: () -> Unit,
    onDismissStartError: () -> Unit,
    onDismissSubmitError: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Pengerjaan Kuis",
                        modifier = Modifier.semantics { heading() },
                    )
                },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("Kembali")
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
            when {
                uiState.isLoadingQuiz -> {
                    Text(text = "Memuat kuis...")
                }

                uiState.quizError != null -> {
                    Text(text = "Error: ${uiState.quizError}")
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = onRetryLoad) {
                        Text("Coba Lagi")
                    }
                }

                uiState.quizVersion != null -> {
                    val quiz = uiState.quizVersion

                    if (uiState.activeAttempt == null) {
                        Text(
                            text = "Versi Kuis: ${quiz.versionNumber}",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        if (!quiz.instructions.isNullOrBlank()) {
                            Text(text = "Petunjuk: ${quiz.instructions}")
                            Spacer(modifier = Modifier.height(8.dp))
                        }

                        if (quiz.maxAttempts != null) {
                            Text(text = "Batas Percobaan: ${quiz.maxAttempts}")
                            Spacer(modifier = Modifier.height(8.dp))
                        }

                        Text(text = "Jumlah Soal: ${quiz.questions.size}")
                        Spacer(modifier = Modifier.height(16.dp))

                        if (uiState.startError != null) {
                            Text(
                                text = "Gagal memulai kuis: ${uiState.startError}",
                                color = MaterialTheme.colorScheme.error,
                            )
                            TextButton(onClick = onDismissStartError) {
                                Text("Tutup")
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }

                        Button(
                            onClick = onStartAttempt,
                            enabled = !uiState.isStarting,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            if (uiState.isStarting) {
                                Text("Memulai Kuis...")
                            } else {
                                Text("Mulai Kuis")
                            }
                        }
                    } else {
                        val attempt = uiState.activeAttempt
                        Text(
                            text = "Attempt #${attempt.attemptNumber} (${attempt.status})",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider()
                        Spacer(modifier = Modifier.height(12.dp))

                        val sortedQuestions = quiz.questions.sortedBy { it.position }
                        sortedQuestions.forEachIndexed { index, question ->
                            Text(
                                text = "Soal ${index + 1}: ${question.promptText} (${question.points} poin)",
                                style = MaterialTheme.typography.titleSmall,
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            val sortedOptions = question.options.sortedBy { it.position }
                            sortedOptions.forEach { option ->
                                val isSelected = uiState.userAnswers[question.id] == option.id
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(enabled = !uiState.isSubmitting) {
                                            onSelectOption(question.id, option.id)
                                        }
                                        .padding(vertical = 4.dp),
                                ) {
                                    RadioButton(
                                        selected = isSelected,
                                        onClick = if (!uiState.isSubmitting) {
                                            { onSelectOption(question.id, option.id) }
                                        } else null,
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(text = option.contentText)
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            HorizontalDivider()
                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        if (uiState.submitError != null) {
                            Text(
                                text = "Gagal mengirim jawaban: ${uiState.submitError}",
                                color = MaterialTheme.colorScheme.error,
                            )
                            TextButton(onClick = onDismissSubmitError) {
                                Text("Tutup")
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }

                        Button(
                            onClick = onSubmitAttempt,
                            enabled = !uiState.isSubmitting,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            if (uiState.isSubmitting) {
                                Text("Mengirim Jawaban...")
                            } else {
                                Text("Kirim Jawaban")
                            }
                        }
                    }
                }
            }
        }
    }
}
