package com.example.ocula_app.feature.student.learning

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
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
import com.example.ocula_app.data.remote.content.formatFileSize
import com.example.ocula_app.domain.model.MaterialAttachment
import com.example.ocula_app.domain.model.MaterialBlock
import com.example.ocula_app.domain.model.MaterialProgressStatus

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentMaterialScreen(
    uiState: StudentMaterialUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onMarkCompleted: () -> Unit,
    onDismissUpdateProgressError: () -> Unit,
    modifier: Modifier = Modifier,
    onDownloadAttachment: (MaterialAttachment) -> Unit = {},
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Materi",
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
                uiState.isLoadingMaterial -> {
                    Text(text = "Memuat materi...")
                }

                uiState.errorMessage != null -> {
                    Text(text = "Error: ${uiState.errorMessage}")
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = onRetry) {
                        Text("Coba Lagi")
                    }
                }

                uiState.material != null -> {
                    val material = uiState.material

                    // Title
                    Text(
                        text = material.title,
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.semantics { heading() },
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    // Progress status
                    val statusLabel = when (uiState.progressStatus) {
                        MaterialProgressStatus.COMPLETED -> "COMPLETED"
                        MaterialProgressStatus.IN_PROGRESS -> "IN_PROGRESS"
                        null -> "BELUM MULAI"
                    }
                    Text(
                        text = "Status Progres: $statusLabel",
                        style = MaterialTheme.typography.bodyMedium,
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(16.dp))

                    // Description
                    if (!material.description.isNullOrBlank()) {
                        Text(
                            text = material.description,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    // Content text blocks
                    if (material.content.blocks.isEmpty() && material.description.isNullOrBlank()) {
                        Text(text = "Tidak ada isi materi.")
                    } else {
                        material.content.blocks.forEach { block ->
                            when (block) {
                                is MaterialBlock.Text -> {
                                    Text(
                                        text = block.text,
                                        style = MaterialTheme.typography.bodyLarge,
                                        modifier = Modifier.padding(vertical = 4.dp),
                                    )
                                }
                                is MaterialBlock.TextBlock -> {
                                    Text(
                                        text = block.text,
                                        style = MaterialTheme.typography.bodyLarge,
                                        modifier = Modifier.padding(vertical = 4.dp),
                                    )
                                }
                                is MaterialBlock.Unsupported -> {
                                    Text(
                                        text = "[Tipe tidak didukung: ${block.rawType}]",
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.padding(vertical = 4.dp),
                                    )
                                }
                                is MaterialBlock.UnsupportedBlock -> {
                                    Text(
                                        text = "[Tipe tidak didukung: ${block.rawType}]",
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.padding(vertical = 4.dp),
                                    )
                                }
                            }
                        }
                    }

                    // Attachments Section
                    if (uiState.isLoadingAttachments || uiState.attachments.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(20.dp))
                        HorizontalDivider()
                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "Lampiran Materi",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.semantics { heading() },
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        if (uiState.isLoadingAttachments) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.padding(end = 8.dp))
                                Text("Memuat lampiran...")
                            }
                        } else {
                            uiState.attachments.forEach { attachment ->
                                StudentAttachmentItemCard(
                                    attachment = attachment,
                                    isDownloading = uiState.downloadingAttachmentId == attachment.id,
                                    onDownload = { onDownloadAttachment(attachment) },
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                        }

                        if (!uiState.attachmentError.isNullOrBlank()) {
                            Text(
                                text = uiState.attachmentError,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(16.dp))

                    // Update progress error message
                    if (uiState.updateProgressError != null) {
                        Text(
                            text = "Gagal memperbarui progres: ${uiState.updateProgressError}",
                            color = MaterialTheme.colorScheme.error,
                        )
                        TextButton(onClick = onDismissUpdateProgressError) {
                            Text("Tutup")
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    // Mark completed button
                    val isCompleted = uiState.progressStatus == MaterialProgressStatus.COMPLETED
                    val isButtonDisabled = uiState.isUpdatingProgress || isCompleted

                    Button(
                        onClick = onMarkCompleted,
                        enabled = !isButtonDisabled,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        if (uiState.isUpdatingProgress) {
                            Text("Memproses...")
                        } else if (isCompleted) {
                            Text("Selesai")
                        } else {
                            Text("Tandai Selesai")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StudentAttachmentItemCard(
    attachment: MaterialAttachment,
    isDownloading: Boolean,
    onDownload: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
        ),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = attachment.fileName,
                    style = MaterialTheme.typography.bodyLarge,
                )
                Text(
                    text = "${attachment.fileType.uppercase()} • ${formatFileSize(attachment.sizeBytes)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            TextButton(
                onClick = onDownload,
                enabled = !isDownloading,
            ) {
                if (isDownloading) {
                    CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.padding(end = 4.dp))
                }
                Text("Buka / Unduh")
            }
        }
    }
}
