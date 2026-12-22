package com.example.ocula_app.feature.student.result

import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.ocula_app.domain.model.QuizAttemptResult
import java.math.BigDecimal

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentQuizResultScreen(
    uiState: StudentQuizResultUiState,
    onNavigateToSubjects: () -> Unit,
    onLoadHistory: () -> Unit,
    onRetryDetail: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Hasil Kuis",
                        modifier = Modifier.semantics { heading() },
                    )
                },
                navigationIcon = {
                    TextButton(onClick = onNavigateToSubjects) {
                        Text("Mata Pelajaran")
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
                uiState.isLoadingDetail -> {
                    Text(text = "Memuat hasil kuis...")
                }

                uiState.detailError != null -> {
                    Text(text = "Error: ${uiState.detailError}")
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = onRetryDetail) {
                        Text("Coba Lagi")
                    }
                }

                uiState.attemptResult != null -> {
                    val attempt = uiState.attemptResult

                    Text(
                        text = "Ringkasan Hasil Kuis",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.semantics { heading() },
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Text(text = "Percobaan Ke: #${attempt.attemptNumber}")
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "Status: ${attempt.status}")
                    Spacer(modifier = Modifier.height(4.dp))

                    val scoreText = if (attempt.score != null && attempt.maxScore != null) {
                        "${attempt.score} / ${attempt.maxScore}"
                    } else if (attempt.score != null) {
                        "${attempt.score}"
                    } else {
                        "Belum dinilai / Tidak ada skor"
                    }
                    Text(
                        text = "Nilai: $scoreText",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Spacer(modifier = Modifier.height(4.dp))

                    Text(text = "Waktu Mulai: ${attempt.startedAt}")
                    if (!attempt.submittedAt.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "Waktu Selesai: ${attempt.submittedAt}")
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = onNavigateToSubjects,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Kembali ke Mata Pelajaran")
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedButton(
                        onClick = onLoadHistory,
                        enabled = !uiState.isLoadingHistory,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(if (uiState.isLoadingHistory) "Memuat Riwayat..." else "Lihat Riwayat Attempt")
                    }

                    if (uiState.showHistory) {
                        Spacer(modifier = Modifier.height(16.dp))
                        HorizontalDivider()
                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "Riwayat Percobaan Kuis",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.semantics { heading() },
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        when {
                            uiState.isLoadingHistory -> {
                                Text(text = "Memuat riwayat attempt...")
                            }

                            uiState.historyError != null -> {
                                Text(
                                    text = "Gagal memuat riwayat: ${uiState.historyError}",
                                    color = MaterialTheme.colorScheme.error,
                                )
                                TextButton(onClick = onLoadHistory) {
                                    Text("Coba Lagi")
                                }
                            }

                            uiState.historyAttempts != null -> {
                                val list = uiState.historyAttempts
                                if (list.isEmpty()) {
                                    Text(text = "Belum ada riwayat percobaan.")
                                } else {
                                    list.forEach { item ->
                                        val itemScore = if (item.score != null && item.maxScore != null) {
                                            "${item.score}/${item.maxScore}"
                                        } else {
                                            "-"
                                        }
                                        Text(
                                            text = "Attempt #${item.attemptNumber} • Status: ${item.status} • Nilai: $itemScore",
                                            style = MaterialTheme.typography.bodyMedium,
                                            modifier = Modifier.padding(vertical = 4.dp),
                                        )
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
