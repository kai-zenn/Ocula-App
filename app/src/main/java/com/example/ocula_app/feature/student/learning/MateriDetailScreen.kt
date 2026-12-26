package com.example.ocula_app.feature.student.learning

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val MateriPrimaryPressed = Color(0xFF0A6E66)
private val MateriPrimary = Color(0xFF0E8A7F)
private val MateriPrimarySoft = Color(0xFFDDF3F0)
private val MateriTextPrimary = Color(0xFF111A18)
private val MateriTextSecondary = Color(0xFF4F5B58)
private val MateriTextDisabled = Color(0xFFA3ADAA)
private val MateriOutline = Color(0xFFD5DEDA)

// TODO: ganti ke Lexend dari resource yang sudah dipakai di RoomUi.kt
private val MateriHeadingFont = FontFamily.Default

sealed class MateriBlock {
    data class Heading(val text: String) : MateriBlock()
    data class Paragraph(val text: String) : MateriBlock()
    data class Bullets(val items: List<String>) : MateriBlock()
}

@Composable
fun MateriDetailScreen(
    title: String,
    blocks: List<MateriBlock>,
    attachmentName: String?,
    attachmentInfo: String?,
    onBack: () -> Unit,
    onDownloadAttachment: () -> Unit,
    onFinishReading: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize().background(Color.White)) {
        // Header solid primary-pressed
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(128.dp)
                .background(MateriPrimaryPressed)
                .statusBarsPadding(),
            contentAlignment = Alignment.BottomStart
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 4.dp, end = 20.dp, bottom = 36.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.Filled.ArrowBack,
                        contentDescription = "Kembali",
                        tint = Color.White
                    )
                }
                Text(
                    text = title,
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Sheet putih 24dp di atas header (menimpa 24dp bagian bawah header)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 104.dp)
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .background(Color.White)
                .padding(horizontal = 20.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "Sedang dibaca",
                    color = MateriTextSecondary,
                    fontSize = 18.sp,
                    lineHeight = 28.sp
                )

                if (blocks.isEmpty()) {
                    Text(
                        text = "Isi materi ini belum tersedia.",
                        color = MateriTextSecondary,
                        fontSize = 18.sp,
                        lineHeight = 28.sp
                    )
                } else {
                    blocks.forEach { block ->
                        when (block) {
                            is MateriBlock.Heading -> Text(
                                text = block.text,
                                color = MateriTextPrimary,
                                fontFamily = MateriHeadingFont,
                                fontSize = 24.sp,
                                lineHeight = 30.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            is MateriBlock.Paragraph -> Text(
                                text = block.text,
                                color = MateriTextPrimary,
                                fontSize = 18.sp,
                                lineHeight = 28.sp
                            )
                            is MateriBlock.Bullets -> Column(
                                modifier = Modifier.padding(start = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                block.items.forEach { item ->
                                    Row {
                                        Text(
                                            text = "•  ",
                                            color = MateriTextPrimary,
                                            fontSize = 18.sp,
                                            lineHeight = 28.sp
                                        )
                                        Text(
                                            text = item,
                                            color = MateriTextPrimary,
                                            fontSize = 18.sp,
                                            lineHeight = 28.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (attachmentName != null) {
                    Text(
                        text = "Lampiran",
                        color = MateriTextPrimary,
                        fontFamily = MateriHeadingFont,
                        fontSize = 20.sp,
                        lineHeight = 28.sp,
                        fontWeight = FontWeight.Medium
                    )
                    AttachmentCard(
                        name = attachmentName,
                        info = attachmentInfo.orEmpty(),
                        onClick = onDownloadAttachment
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            Button(
                onClick = onFinishReading,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .navigationBarsPadding()
                    .padding(bottom = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MateriPrimaryPressed,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = "Selesai membaca",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun AttachmentCard(
    name: String,
    info: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 72.dp)
            .border(1.dp, MateriOutline, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(MateriPrimarySoft),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "PDF", color = MateriPrimaryPressed, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = name,
                color = MateriTextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (info.isNotEmpty()) {
                Text(
                    text = info,
                    color = MateriTextSecondary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
        Text(text = "↓", color = MateriPrimaryPressed, fontSize = 20.sp, fontWeight = FontWeight.Bold)
    }
}

@Preview(showBackground = true)
@Composable
private fun MateriDetailScreenPreview() {
    MateriDetailScreen(
        title = "Pecahan Senilai",
        blocks = listOf(
            MateriBlock.Heading("Pengertian Pecahan"),
            MateriBlock.Paragraph("Pecahan adalah bagian dari keseluruhan."),
            MateriBlock.Bullets(listOf("Pembilang di atas", "Penyebut di bawah"))
        ),
        attachmentName = "Ringkasan Pecahan.pdf",
        attachmentInfo = "1.2 MB",
        onBack = {},
        onDownloadAttachment = {},
        onFinishReading = {}
    )
}
//
//@Preview(showBackground = true)
//@Composable
//private fun MateriDetailScreenEmptyPreview() {
//    MateriDetailScreen(
//        title = "Materi Kosong",
//        blocks = emptyList(),
//        attachmentName = null,
//        attachmentInfo = null,
//        onBack = {},
//        onDownloadAttachment = {},
//        onFinishReading = {}
//    )
//}
