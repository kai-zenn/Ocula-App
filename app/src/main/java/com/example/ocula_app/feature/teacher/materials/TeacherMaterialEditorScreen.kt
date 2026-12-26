package com.example.ocula_app.feature.teacher.materials

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import com.example.ocula_app.data.remote.content.formatFileSize
import com.example.ocula_app.domain.model.MaterialAttachment
import com.example.ocula_app.domain.model.PublicationStatus
import com.example.ocula_app.ui.theme.OculaTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeacherMaterialEditorScreen(
    state: TeacherMaterialEditorUiState,
    onBackClick: () -> Unit,
    onTitleChanged: (String) -> Unit,
    onDescChanged: (String) -> Unit,
    onContentTextChanged: (String) -> Unit,
    onSaveClick: () -> Unit,
    onPublishClick: () -> Unit,
    onArchiveClick: () -> Unit,
    onRetryClick: () -> Unit,
    modifier: Modifier = Modifier,
    onAddAttachmentClick: () -> Unit = {},
    onDismissPermissionConsent: () -> Unit = {},
    onConsentGranted: () -> Unit = {},
    onConfirmDeleteAttachment: (MaterialAttachment) -> Unit = {},
    onDismissDeleteConsent: () -> Unit = {},
    onDeleteAttachment: (String) -> Unit = {},
    onDownloadAttachment: (MaterialAttachment) -> Unit = {},
) {
    val isEditMode = !state.materialId.isNullOrBlank()
    val isDraft = state.publicationStatus == PublicationStatus.DRAFT
    val isPublished = state.publicationStatus == PublicationStatus.PUBLISHED
    val isArchived = state.publicationStatus == PublicationStatus.ARCHIVED
    val isBusy = state.isSaving || state.isPublishing || state.isArchiving || state.isUploadingAttachment

    val titleText = if (isEditMode) "Detail & Edit Materi" else "Buat Materi Baru"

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
                if (isEditMode) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "Status Publikasi:",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        PublicationStatusBadge(status = state.publicationStatus)
                    }
                }

                OutlinedTextField(
                    value = state.titleInput,
                    onValueChange = onTitleChanged,
                    label = { Text("Judul Materi *") },
                    enabled = isDraft,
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
                    enabled = isDraft,
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth(),
                )

                OutlinedTextField(
                    value = state.contentTextInput,
                    onValueChange = onContentTextChanged,
                    label = { Text("Teks Konten Materi") },
                    enabled = isDraft,
                    minLines = 5,
                    maxLines = 10,
                    modifier = Modifier.fillMaxWidth(),
                )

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

                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                // LAMPIRAN MATERI SECTION
                Text(
                    text = "Lampiran Materi",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.semantics { heading() },
                )

                if (!isEditMode) {
                    Text(
                        text = "Simpan materi terlebih dahulu untuk menambahkan lampiran file (PDF, DOCX, PPTX).",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    if (state.isLoadingAttachments) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.padding(end = 8.dp))
                            Text("Memuat lampiran...")
                        }
                    } else if (state.attachments.isEmpty()) {
                        Text(
                            text = "Belum ada lampiran file.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        state.attachments.forEach { attachment ->
                            AttachmentItemCard(
                                attachment = attachment,
                                isDraft = isDraft,
                                isDownloading = state.downloadingAttachmentId == attachment.id,
                                isDeleting = state.deletingAttachmentId == attachment.id,
                                isBusy = isBusy,
                                onDownload = { onDownloadAttachment(attachment) },
                                onDelete = { onConfirmDeleteAttachment(attachment) },
                            )
                        }
                    }

                    if (state.isUploadingAttachment) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.padding(end = 8.dp))
                            Text("Mengunggah lampiran...")
                        }
                    }

                    if (!state.attachmentError.isNullOrBlank()) {
                        Text(
                            text = state.attachmentError,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }

                    if (isDraft) {
                        OutlinedButton(
                            onClick = onAddAttachmentClick,
                            enabled = !isBusy,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("Tambah Lampiran")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                if (isDraft) {
                    Button(
                        onClick = onSaveClick,
                        enabled = !isBusy && state.titleInput.isNotBlank(),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        if (state.isSaving) {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp,
                                modifier = Modifier.padding(end = 8.dp),
                            )
                        }
                        Text(if (isEditMode) "Simpan Perubahan" else "Buat Materi")
                    }
                }

                if (isEditMode && isDraft) {
                    OutlinedButton(
                        onClick = onPublishClick,
                        enabled = !isBusy,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        if (state.isPublishing) {
                            CircularProgressIndicator(
                                strokeWidth = 2.dp,
                                modifier = Modifier.padding(end = 8.dp),
                            )
                        }
                        Text("Publikasikan Materi")
                    }
                }

                if (isEditMode && !isArchived) {
                    OutlinedButton(
                        onClick = onArchiveClick,
                        enabled = !isBusy,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        if (state.isArchiving) {
                            CircularProgressIndicator(
                                strokeWidth = 2.dp,
                                modifier = Modifier.padding(end = 8.dp),
                            )
                        }
                        Text("Arsipkan Materi", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }

    // Permission consent dialog
    if (state.showPermissionConsentDialog) {
        AlertDialog(
            onDismissRequest = onDismissPermissionConsent,
            title = { Text("Persetujuan Akses File") },
            text = { Text("Aplikasi memerlukan izin untuk memilih dan mengunggah file lampiran (PDF, DOCX, PPTX). Lanjutkan?") },
            confirmButton = {
                TextButton(onClick = onConsentGranted) {
                    Text("Lanjutkan")
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissPermissionConsent) {
                    Text("Batal")
                }
            },
        )
    }

    // Delete attachment confirmation dialog
    if (state.attachmentToDelete != null) {
        val attachment = state.attachmentToDelete
        AlertDialog(
            onDismissRequest = onDismissDeleteConsent,
            title = { Text("Hapus Lampiran") },
            text = { Text("Apakah Anda yakin ingin menghapus lampiran '${attachment.fileName}'?") },
            confirmButton = {
                TextButton(onClick = { onDeleteAttachment(attachment.id) }) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissDeleteConsent) {
                    Text("Batal")
                }
            },
        )
    }
}

@Composable
private fun AttachmentItemCard(
    attachment: MaterialAttachment,
    isDraft: Boolean,
    isDownloading: Boolean,
    isDeleting: Boolean,
    isBusy: Boolean,
    onDownload: () -> Unit,
    onDelete: () -> Unit,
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
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(
                    onClick = onDownload,
                    enabled = !isBusy && !isDownloading && !isDeleting,
                ) {
                    if (isDownloading) {
                        CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.padding(end = 4.dp))
                    }
                    Text("Unduh")
                }
                if (isDraft) {
                    Spacer(modifier = Modifier.width(4.dp))
                    TextButton(
                        onClick = onDelete,
                        enabled = !isBusy && !isDownloading && !isDeleting,
                    ) {
                        if (isDeleting) {
                            CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.padding(end = 4.dp))
                        }
                        Text("Hapus", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

@Composable
private fun PublicationStatusBadge(
    status: PublicationStatus,
    modifier: Modifier = Modifier,
) {
    val containerColor = when (status) {
        PublicationStatus.PUBLISHED -> MaterialTheme.colorScheme.primaryContainer
        PublicationStatus.ARCHIVED -> MaterialTheme.colorScheme.surfaceVariant
        PublicationStatus.DRAFT -> MaterialTheme.colorScheme.tertiaryContainer
    }
    val contentColor = when (status) {
        PublicationStatus.PUBLISHED -> MaterialTheme.colorScheme.onPrimaryContainer
        PublicationStatus.ARCHIVED -> MaterialTheme.colorScheme.onSurfaceVariant
        PublicationStatus.DRAFT -> MaterialTheme.colorScheme.onTertiaryContainer
    }

    Card(
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
            contentColor = contentColor,
        ),
        modifier = modifier,
    ) {
        Text(
            text = when (status) {
                PublicationStatus.PUBLISHED -> "Publik"
                PublicationStatus.ARCHIVED -> "Arsip"
                PublicationStatus.DRAFT -> "Draft"
            },
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun TeacherMaterialEditorScreenPreview() {
    OculaTheme {
        TeacherMaterialEditorScreen(
            state = TeacherMaterialEditorUiState(
                isLoading = false,
                titleInput = "Pengenalan Aljabar",
                descInput = "Materi dasar aljabar untuk kelas 10",
                contentTextInput = "Isi materi pembelajaran aljabar...",
                publicationStatus = PublicationStatus.DRAFT,
            ),
            onBackClick = {},
            onTitleChanged = {},
            onDescChanged = {},
            onContentTextChanged = {},
            onSaveClick = {},
            onPublishClick = {},
            onArchiveClick = {},
            onRetryClick = {},
        )
    }
}
