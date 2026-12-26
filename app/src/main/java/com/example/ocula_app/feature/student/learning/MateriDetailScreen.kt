package com.example.ocula_app.feature.student.learning

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.ocula_app.feature.student.room.RoomBodyStyle
import com.example.ocula_app.feature.student.room.RoomCaptionStyle
import com.example.ocula_app.feature.student.room.RoomLabelStyle
import com.example.ocula_app.feature.student.room.RoomOutline
import com.example.ocula_app.feature.student.room.RoomPrimaryButton
import com.example.ocula_app.feature.student.room.RoomPrimaryPressed
import com.example.ocula_app.feature.student.room.RoomSectionStyle
import com.example.ocula_app.feature.student.room.RoomSheetScaffold
import com.example.ocula_app.feature.student.room.RoomSolidHeader
import com.example.ocula_app.feature.student.room.RoomTextPrimary
import com.example.ocula_app.feature.student.room.RoomTextSecondary
import com.example.ocula_app.feature.student.room.RoomTitleStyle

sealed class MateriBlock {
    data class Heading(val text: String) : MateriBlock()
    data class Paragraph(val text: String) : MateriBlock()
    data class Bullets(val items: List<String>) : MateriBlock()
}

/**
 * Layar baca materi (S4): header solid, lembar putih berisi isi materi, lampiran, dan tombol selesai.
 */
@Composable
fun MateriDetailScreen(
    title: String,
    blocks: List<MateriBlock>,
    attachmentName: String?,
    attachmentInfo: String?,
    onBack: () -> Unit,
    onDownloadAttachment: () -> Unit,
    onFinishReading: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize()) {
        RoomSheetScaffold(
            header = {
                RoomSolidHeader(title = title, onBack = onBack)
            },
            sheetContent = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Text(
                        text = "Sedang dibaca",
                        style = RoomBodyStyle,
                        color = RoomTextSecondary,
                    )

                    if (blocks.isEmpty()) {
                        Text(
                            text = "Isi materi ini belum tersedia.",
                            style = RoomBodyStyle,
                            color = RoomTextSecondary,
                        )
                    } else {
                        blocks.forEach { block -> MateriBlockContent(block) }
                    }

                    if (attachmentName != null) {
                        Text(
                            text = "Lampiran",
                            style = RoomSectionStyle,
                            color = RoomTextPrimary,
                            modifier = Modifier.padding(top = 8.dp),
                        )
                        AttachmentCard(
                            name = attachmentName,
                            info = attachmentInfo.orEmpty(),
                            onClick = onDownloadAttachment,
                        )
                    }
                }

                RoomPrimaryButton(
                    text = "Selesai membaca",
                    onClick = onFinishReading,
                    modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 16.dp),
                )
            },
        )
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
            modifier = Modifier.padding(start = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            block.items.forEach { item ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "•",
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
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 72.dp)
            .border(1.dp, RoomOutline, shape)
            .clip(shape)
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(
            imageVector = Icons.Filled.Description,
            contentDescription = null,
            tint = RoomPrimaryPressed,
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = name,
                style = RoomLabelStyle,
                color = RoomTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (info.isNotEmpty()) {
                Text(
                    text = info,
                    style = RoomCaptionStyle,
                    color = RoomTextSecondary,
                )
            }
        }
        Icon(
            imageVector = Icons.Filled.Download,
            contentDescription = "Unduh lampiran",
            tint = RoomPrimaryPressed,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun MateriDetailScreenPreview() {
    MateriDetailScreen(
        title = "Mengenal Pecahan Sederhana",
        blocks = listOf(
            MateriBlock.Heading("Apa itu pecahan?"),
            MateriBlock.Paragraph("Pecahan adalah bagian dari satu benda utuh yang dibagi menjadi beberapa bagian yang sama besar."),
            MateriBlock.Bullets(listOf("Angka di bagian atas disebut pembilang.", "Angka di bagian bawah disebut penyebut.")),
        ),
        attachmentName = "Ringkasan Pecahan.pdf",
        attachmentInfo = "1.2 MB",
        onBack = {},
        onDownloadAttachment = {},
        onFinishReading = {},
    )
}
