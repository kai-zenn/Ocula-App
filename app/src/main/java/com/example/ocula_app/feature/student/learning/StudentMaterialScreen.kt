package com.example.ocula_app.feature.student.learning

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
import com.example.ocula_app.ui.components.OculaTopAppBar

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
    Box(modifier = modifier.fillMaxSize()) {
        when {
            uiState.isLoadingMaterial -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }

            uiState.errorMessage != null && uiState.material == null -> {
                Column(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(text = "Error: ${uiState.errorMessage}")
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = onRetry) {
                        Text("Coba Lagi")
                    }
                }
            }

            uiState.material != null -> {
                val material = uiState.material
                val blocks = mutableListOf<MateriBlock>()
                if (!material.description.isNullOrBlank()) {
                    blocks.add(MateriBlock.Paragraph(material.description))
                }
                material.content.blocks.forEach { domainBlock ->
                    when (domainBlock) {
                        is MaterialBlock.Text -> blocks.add(MateriBlock.Paragraph(domainBlock.text))
                        is MaterialBlock.TextBlock -> blocks.add(MateriBlock.Paragraph(domainBlock.text))
                        is MaterialBlock.Unsupported -> {}
                        is MaterialBlock.UnsupportedBlock -> {}
                    }
                }
                val firstAttachment = uiState.attachments.firstOrNull()

                MateriDetailScreen(
                    title = material.title,
                    blocks = blocks,
                    attachmentName = firstAttachment?.fileName,
                    attachmentInfo = firstAttachment?.let { formatFileSize(it.sizeBytes) },
                    onBack = onBack,
                    onDownloadAttachment = {
                        firstAttachment?.let { onDownloadAttachment(it) }
                    },
                    onFinishReading = onMarkCompleted,
                )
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
