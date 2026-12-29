package com.example.ocula_app.feature.student.learning

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ocula_app.data.remote.content.formatFileSize
import com.example.ocula_app.domain.model.MaterialAttachment
import com.example.ocula_app.domain.model.MaterialBlock
import com.example.ocula_app.feature.student.room.RoomEmptyState
import com.example.ocula_app.feature.student.room.RoomPrimary
import com.example.ocula_app.feature.student.room.RoomPrimaryButton
import com.example.ocula_app.feature.student.room.RoomSheetScaffold
import com.example.ocula_app.feature.student.room.RoomSolidHeader

@Composable
fun StudentMaterialScreen(
    uiState: StudentMaterialUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onMarkCompleted: () -> Unit,
    onDismissUpdateProgressError: () -> Unit,
    modifier: Modifier = Modifier,
    onDownloadAttachment: (MaterialAttachment) -> Unit = {},
    onNavigateToReader: (attachmentId: String) -> Unit = {},
) {
    val material = uiState.material
    Box(modifier = modifier.fillMaxSize()) {
        when {
            uiState.isLoadingMaterial -> {
                RoomSheetScaffold(
                    header = { RoomSolidHeader(title = "Materi", onBack = onBack) },
                    sheetContent = {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = RoomPrimary)
                        }
                    },
                )
            }

            uiState.errorMessage != null && material == null -> {
                RoomSheetScaffold(
                    header = { RoomSolidHeader(title = "Materi", onBack = onBack) },
                    sheetContent = {
                        RoomEmptyState(
                            title = "Materi belum bisa dimuat",
                            body = uiState.errorMessage.orEmpty(),
                            modifier = Modifier.weight(1f),
                        )
                        RoomPrimaryButton(
                            text = "Coba lagi",
                            onClick = onRetry,
                            modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 24.dp),
                        )
                    },
                )
            }

            material != null -> {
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

                val attachmentPreview = when {
                    uiState.isLoadingAttachments -> AttachmentPreviewUi.Loading(
                        fileName = firstAttachment?.fileName ?: "Lampiran",
                    )
                    uiState.attachmentError != null && firstAttachment == null -> AttachmentPreviewUi.Failed(
                        fileName = "Lampiran",
                    )
                    firstAttachment != null -> AttachmentPreviewUi.Ready(
                        fileName = firstAttachment.fileName,
                        info = formatFileSize(firstAttachment.sizeBytes),
                    )
                    else -> AttachmentPreviewUi.None
                }

                MateriDetailScreen(
                    title = material.title,
                    blocks = blocks,
                    attachment = attachmentPreview,
                    progressStatus = uiState.progressStatus,
                    onBack = onBack,
                    onOpenReader = {
                        firstAttachment?.let { onNavigateToReader(it.id) }
                    },
                    onOpenOriginal = {
                        firstAttachment?.let { onDownloadAttachment(it) }
                    },
                    onFinishReading = onMarkCompleted,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }
}
