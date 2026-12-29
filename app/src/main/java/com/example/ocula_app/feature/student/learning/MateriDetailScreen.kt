package com.example.ocula_app.feature.student.learning

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ocula_app.feature.student.room.RoomBodyStyle
import com.example.ocula_app.feature.student.room.RoomBorder
import com.example.ocula_app.feature.student.room.RoomButtonStyle
import com.example.ocula_app.feature.student.room.RoomCaptionStyle
import com.example.ocula_app.feature.student.room.RoomLexend
import com.example.ocula_app.feature.student.room.RoomOutline
import com.example.ocula_app.feature.student.room.RoomPrimaryButton
import com.example.ocula_app.feature.student.room.RoomPrimaryPressed
import com.example.ocula_app.feature.student.room.RoomPrimarySoft
import com.example.ocula_app.feature.student.room.RoomSheetScaffold
import com.example.ocula_app.feature.student.room.RoomSolidHeader
import com.example.ocula_app.feature.student.room.RoomTextPrimary
import com.example.ocula_app.core.gaze.ui.gazeTarget
import com.example.ocula_app.feature.student.room.RoomTextSecondary
import com.example.ocula_app.feature.student.room.RoomTitleStyle
import com.example.ocula_app.domain.model.MaterialProgressStatus

sealed class MateriBlock {
    data class Heading(val text: String) : MateriBlock()
    data class Paragraph(val text: String) : MateriBlock()
    data class Bullets(val items: List<String>) : MateriBlock()
}

sealed interface AttachmentPreviewUi {
    data object None : AttachmentPreviewUi

    data class Loading(val fileName: String) : AttachmentPreviewUi

    data class Failed(val fileName: String) : AttachmentPreviewUi

    data class Ready(val fileName: String, val info: String) : AttachmentPreviewUi
}

private val MateriSectionTitleStyle = TextStyle(
    fontFamily = RoomLexend,
    fontWeight = FontWeight.SemiBold,
    fontSize = 18.sp,
    lineHeight = 24.sp,
)

private val MateriFileNameStyle = TextStyle(
    fontFamily = RoomLexend,
    fontWeight = FontWeight.Medium,
    fontSize = 16.sp,
    lineHeight = 22.sp,
)

/**
 * Layar baca materi: header, isi materi, lampiran, dan tombol selesai.
 */
@Composable
fun MateriDetailScreen(
    title: String,
    blocks: List<MateriBlock>,
    attachment: AttachmentPreviewUi,
    onBack: () -> Unit,
    onOpenReader: () -> Unit,
    onOpenOriginal: () -> Unit,
    onFinishReading: () -> Unit,
    modifier: Modifier = Modifier,
    progressStatus: MaterialProgressStatus? = null,
) {
    val hasContent = blocks.isNotEmpty()
    val hasAttachment = attachment !is AttachmentPreviewUi.None
    val progressLabel = when (progressStatus) {
        MaterialProgressStatus.IN_PROGRESS -> "Sedang dibaca"
        MaterialProgressStatus.COMPLETED -> "Sudah selesai"
        null -> "Belum dibuka"
    }
    Box(modifier = modifier.fillMaxSize()) {
        RoomSheetScaffold(
            header = {
                RoomSolidHeader(title = title, onBack = onBack)
            },
            sheetContent = {
                if (!hasContent && !hasAttachment) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(start = 20.dp, top = 24.dp, end = 20.dp, bottom = 32.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = "Isi materi ini belum tersedia.",
                            style = RoomBodyStyle,
                            color = RoomTextSecondary,
                            textAlign = TextAlign.Center,
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                            .padding(start = 20.dp, top = 24.dp, end = 20.dp, bottom = 32.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Text(
                            text = progressLabel,
                            style = RoomBodyStyle.copy(fontSize = 15.sp, lineHeight = 22.5.sp),
                            color = RoomTextSecondary,
                        )
                        if (hasContent) {
                            blocks.forEach { block -> MateriBlockContent(block) }
                        } else {
                            Text(
                                text = "Isi materi ini belum tersedia.",
                                style = RoomBodyStyle,
                                color = RoomTextSecondary,
                            )
                        }
                        AttachmentSection(
                            attachment = attachment,
                            onOpenReader = onOpenReader,
                            onOpenOriginal = onOpenOriginal,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(RoomBorder),
                    )
                    RoomPrimaryButton(
                        text = "Selesai membaca",
                        onClick = onFinishReading,
                        modifier = Modifier.padding(start = 20.dp, top = 16.dp, end = 20.dp, bottom = 16.dp),
                    )
                }
            },
        )
    }
}

@Composable
private fun AttachmentSection(
    attachment: AttachmentPreviewUi,
    onOpenReader: () -> Unit,
    onOpenOriginal: () -> Unit,
) {
    when (attachment) {
        AttachmentPreviewUi.None -> {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Lampiran",
                    style = MateriSectionTitleStyle,
                    color = RoomTextPrimary,
                )
                Text(
                    text = "Materi ini belum punya lampiran.",
                    style = RoomBodyStyle.copy(fontSize = 16.sp, lineHeight = 24.sp),
                    color = RoomTextSecondary,
                )
            }
        }

        is AttachmentPreviewUi.Ready -> {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Lampiran",
                    style = MateriSectionTitleStyle,
                    color = RoomTextPrimary,
                )
                AttachmentCard(
                    name = attachment.fileName,
                    info = attachment.info,
                    onClick = onOpenReader,
                )
                OriginalFileButton(onClick = onOpenOriginal)
            }
        }

        is AttachmentPreviewUi.Loading -> {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                AttachmentHeader(fileName = attachment.fileName)
                LoadingPreviewCard()
                OriginalFileButton(onClick = onOpenOriginal)
            }
        }

        is AttachmentPreviewUi.Failed -> {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                AttachmentHeader(fileName = attachment.fileName)
                FailedPreviewCard(onOpenOriginal = onOpenOriginal)
            }
        }
    }
}

@Composable
private fun AttachmentHeader(fileName: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = "Lampiran",
            style = MateriSectionTitleStyle,
            color = RoomTextPrimary,
        )
        Text(
            text = fileName,
            modifier = Modifier.weight(1f),
            style = RoomCaptionStyle,
            color = RoomTextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.End,
        )
    }
}

@Composable
private fun OriginalFileButton(onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .gazeTarget { onClick() },
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.5.dp, RoomPrimaryPressed),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color.White,
            contentColor = RoomPrimaryPressed,
        ),
    ) {
        Text(
            text = "Buka file asli",
            style = RoomButtonStyle,
        )
    }
}

@Composable
private fun LoadingPreviewCard() {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 240.dp)
            .shadow(1.dp, shape)
            .background(Color.White, shape)
            .border(1.dp, RoomBorder, shape)
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(40.dp),
            color = RoomPrimaryPressed,
            trackColor = RoomPrimarySoft,
            strokeWidth = 4.dp,
        )
        Text(
            text = "Memuat pratinjau lampiran...",
            modifier = Modifier.padding(top = 12.dp),
            style = RoomBodyStyle.copy(fontSize = 15.sp, lineHeight = 22.5.sp),
            color = RoomTextSecondary,
        )
    }
}

@Composable
private fun FailedPreviewCard(onOpenOriginal: () -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(1.dp, shape)
            .background(Color.White, shape)
            .border(1.dp, RoomBorder, shape)
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "Pratinjau belum tersedia.",
            style = RoomBodyStyle.copy(fontSize = 16.sp, lineHeight = 24.sp),
            color = RoomTextSecondary,
            textAlign = TextAlign.Center,
        )
        OriginalFileButton(onClick = onOpenOriginal)
    }
}

@Composable
private fun MateriBlockContent(block: MateriBlock) {
    when (block) {
        is MateriBlock.Heading -> Text(
            text = block.text,
            style = RoomTitleStyle,
            color = RoomTextPrimary,
        )

        is MateriBlock.Paragraph -> Text(
            text = block.text,
            style = RoomBodyStyle,
            color = RoomTextPrimary,
        )

        is MateriBlock.Bullets -> Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            block.items.forEach { item ->
                Row {
                    Text(
                        text = "•",
                        modifier = Modifier
                            .width(16.dp)
                            .offset(x = (-4).dp),
                        style = RoomBodyStyle,
                        color = RoomTextPrimary,
                    )
                    Text(
                        text = item,
                        style = RoomBodyStyle,
                        color = RoomTextPrimary,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun AttachmentCard(
    name: String,
    info: String,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(16.dp)
    val hint = listOfNotNull(
        info.takeIf { it.isNotBlank() },
        "Ketuk untuk baca layar penuh",
    ).joinToString(separator = " · ")
    val icon = if (name.endsWith(".pdf", ignoreCase = true)) {
        Icons.Filled.PictureAsPdf
    } else {
        Icons.Filled.Description
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 76.dp)
            .border(1.5.dp, RoomOutline, shape)
            .clip(shape)
            .gazeTarget { onClick() }
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = RoomPrimaryPressed,
            modifier = Modifier.size(28.dp),
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = name,
                style = MateriFileNameStyle,
                color = RoomTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = hint,
                style = RoomCaptionStyle,
                color = RoomTextSecondary,
            )
        }
        Icon(
            imageVector = Icons.Filled.OpenInFull,
            contentDescription = "Buka layar penuh",
            tint = RoomPrimaryPressed,
            modifier = Modifier.size(24.dp),
        )
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 884)
@Composable
private fun MateriDetailAttachmentReadyPreview() {
    MateriDetailScreen(
        title = "Mengenal Pecahan Sederhana",
        blocks = listOf(
            MateriBlock.Heading("Apa itu pecahan?"),
            MateriBlock.Paragraph("Pecahan adalah bagian dari satu benda utuh yang dibagi menjadi beberapa bagian yang sama besar."),
            MateriBlock.Bullets(
                listOf(
                    "Angka di bagian atas disebut pembilang.",
                    "Angka di bagian bawah disebut penyebut.",
                    "Contohnya setengah ditulis sebagai satu per dua.",
                ),
            ),
        ),
        attachment = AttachmentPreviewUi.Ready(fileName = "Ringkasan Pecahan.pdf", info = "12 halaman"),
        onBack = {},
        onOpenReader = {},
        onOpenOriginal = {},
        onFinishReading = {},
    )
}

@Preview(showBackground = true, widthDp = 390, heightDp = 884)
@Composable
private fun MateriDetailAttachmentLoadingPreview() {
    MateriDetailScreen(
        title = "Mengenal Pecahan Sederhana",
        blocks = listOf(
            MateriBlock.Heading("Apa itu pecahan?"),
            MateriBlock.Paragraph("Pecahan adalah bagian dari satu benda utuh yang dibagi menjadi beberapa bagian yang sama besar."),
        ),
        attachment = AttachmentPreviewUi.Loading(fileName = "Ringkasan Pecahan.pdf"),
        onBack = {},
        onOpenReader = {},
        onOpenOriginal = {},
        onFinishReading = {},
    )
}

@Preview(showBackground = true, widthDp = 390, heightDp = 884)
@Composable
private fun MateriDetailAttachmentFailedPreview() {
    MateriDetailScreen(
        title = "Mengenal Pecahan Sederhana",
        blocks = listOf(
            MateriBlock.Heading("Apa itu pecahan?"),
            MateriBlock.Paragraph("Pecahan adalah bagian dari satu benda utuh yang dibagi menjadi beberapa bagian yang sama besar."),
        ),
        attachment = AttachmentPreviewUi.Failed(fileName = "Ringkasan Pecahan.pdf"),
        onBack = {},
        onOpenReader = {},
        onOpenOriginal = {},
        onFinishReading = {},
    )
}

@Preview(showBackground = true, widthDp = 390, heightDp = 884)
@Composable
private fun MateriDetailWithoutAttachmentPreview() {
    MateriDetailScreen(
        title = "Mengenal Pecahan Sederhana",
        blocks = listOf(
            MateriBlock.Heading("Apa itu pecahan?"),
            MateriBlock.Paragraph("Pecahan adalah bagian dari satu benda utuh yang dibagi menjadi beberapa bagian yang sama besar."),
            MateriBlock.Bullets(
                listOf(
                    "Angka di bagian atas disebut pembilang.",
                    "Angka di bagian bawah disebut penyebut.",
                    "Contohnya setengah ditulis sebagai satu per dua.",
                ),
            ),
        ),
        attachment = AttachmentPreviewUi.None,
        onBack = {},
        onOpenReader = {},
        onOpenOriginal = {},
        onFinishReading = {},
    )
}

@Preview(showBackground = true, widthDp = 390, heightDp = 884)
@Composable
private fun MateriDetailEmptyPreview() {
    MateriDetailScreen(
        title = "Mengenal Pecahan Sederhana",
        blocks = emptyList(),
        attachment = AttachmentPreviewUi.None,
        onBack = {},
        onOpenReader = {},
        onOpenOriginal = {},
        onFinishReading = {},
    )
}
