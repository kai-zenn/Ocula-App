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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.unit.dp
import com.example.ocula_app.domain.model.PublicationStatus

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
) {
    val isEditMode = !state.materialId.isNullOrBlank()
    val isDraft = state.publicationStatus == PublicationStatus.DRAFT
    val isPublished = state.publicationStatus == PublicationStatus.PUBLISHED
    val isArchived = state.publicationStatus == PublicationStatus.ARCHIVED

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

                Spacer(modifier = Modifier.height(8.dp))

                if (isDraft) {
                    Button(
                        onClick = onSaveClick,
                        enabled = !state.isSaving && !state.isPublishing && !state.isArchiving && state.titleInput.isNotBlank(),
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
                        enabled = !state.isSaving && !state.isPublishing && !state.isArchiving,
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
                        enabled = !state.isSaving && !state.isPublishing && !state.isArchiving,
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
