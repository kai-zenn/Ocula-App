package com.example.ocula_app.feature.student.learning

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ocula_app.feature.student.room.RoomBackground
import com.example.ocula_app.feature.student.room.RoomBodyStyle
import com.example.ocula_app.feature.student.room.RoomBorder
import com.example.ocula_app.feature.student.room.RoomCaptionStyle
import com.example.ocula_app.feature.student.room.RoomLabelStyle
import com.example.ocula_app.feature.student.room.RoomLexend
import com.example.ocula_app.feature.student.room.RoomOutline
import com.example.ocula_app.feature.student.room.RoomPrimaryPressed
import com.example.ocula_app.feature.student.room.RoomPrimarySoft
import com.example.ocula_app.feature.student.room.RoomTextPrimary
import com.example.ocula_app.feature.student.room.RoomTextSecondary
import com.example.ocula_app.feature.student.room.RoomTitleStyle
import com.example.ocula_app.core.gaze.ui.gazeTarget

private val ReaderTitleStyle = TextStyle(
    fontFamily = RoomLexend,
    fontWeight = FontWeight.SemiBold,
    fontSize = 16.sp,
    lineHeight = 22.sp,
)

private val ReaderPageShape = RoundedCornerShape(12.dp)

/**
 * Layar baca lampiran dengan satu halaman per tampilan dan navigasi halaman di bagian bawah.
 * Isi halaman diberikan lewat [pageContent].
 */
@Composable
fun MateriReaderScreen(
    fileName: String,
    currentPage: Int,
    totalPages: Int,
    onBack: () -> Unit,
    onOpenOriginal: () -> Unit,
    onPreviousPage: () -> Unit,
    onNextPage: () -> Unit,
    modifier: Modifier = Modifier,
    pageContent: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(RoomBackground),
    ) {
        ReaderHeader(
            fileName = fileName,
            pageLabel = "Halaman $currentPage dari $totalPages",
            onBack = onBack,
            onOpenOriginal = onOpenOriginal,
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 8.dp),
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .shadow(1.dp, ReaderPageShape)
                    .background(Color.White, ReaderPageShape)
                    .border(1.dp, RoomBorder, ReaderPageShape)
                    .padding(24.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                content = pageContent,
            )
        }
        PageNavigation(
            currentPage = currentPage,
            totalPages = totalPages,
            onPreviousPage = onPreviousPage,
            onNextPage = onNextPage,
        )
    }
}

@Composable
private fun ReaderHeader(
    fileName: String,
    pageLabel: String,
    onBack: () -> Unit,
    onOpenOriginal: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(RoomPrimaryPressed)
            .statusBarsPadding()
            .padding(start = 8.dp, top = 4.dp, end = 12.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack, modifier = Modifier.gazeTarget { onBack() }) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Tutup pratinjau",
                tint = Color.White,
            )
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 4.dp),
        ) {
            Text(
                text = fileName,
                style = ReaderTitleStyle,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = pageLabel,
                style = RoomCaptionStyle.copy(fontSize = 12.sp, lineHeight = 16.5.sp),
                color = RoomPrimarySoft,
            )
        }
        IconButton(onClick = onOpenOriginal, modifier = Modifier.gazeTarget { onOpenOriginal() }) {
            Icon(
                imageVector = Icons.Filled.OpenInNew,
                contentDescription = "Buka file asli",
                tint = Color.White,
            )
        }
    }
}

@Composable
private fun PageNavigation(
    currentPage: Int,
    totalPages: Int,
    onPreviousPage: () -> Unit,
    onNextPage: () -> Unit,
) {
    val canGoBack = currentPage > 1
    val canGoForward = currentPage < totalPages
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .navigationBarsPadding(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(RoomBorder),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedButton(
                onClick = onPreviousPage,
                enabled = canGoBack,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 64.dp)
                    .alpha(if (canGoBack) 1f else 0.4f)
                    .gazeTarget(enabled = canGoBack) { if (canGoBack) onPreviousPage() },
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.5.dp, RoomOutline),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color.White,
                    contentColor = RoomTextPrimary,
                    disabledContainerColor = Color.White,
                    disabledContentColor = RoomTextPrimary,
                ),
                contentPadding = PaddingValues(horizontal = 8.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.ChevronLeft,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Sebelumnya",
                    style = RoomLabelStyle,
                )
            }
            Text(
                text = "$currentPage / $totalPages",
                modifier = Modifier.padding(horizontal = 4.dp),
                style = RoomLabelStyle.copy(fontSize = 14.sp, lineHeight = 20.sp),
                color = RoomTextPrimary,
                textAlign = TextAlign.Center,
            )
            Button(
                onClick = onNextPage,
                enabled = canGoForward,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 64.dp)
                    .alpha(if (canGoForward) 1f else 0.4f)
                    .gazeTarget(enabled = canGoForward) { if (canGoForward) onNextPage() },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = RoomPrimaryPressed,
                    contentColor = Color.White,
                    disabledContainerColor = RoomPrimaryPressed,
                    disabledContentColor = Color.White,
                ),
                contentPadding = PaddingValues(horizontal = 8.dp),
                elevation = null,
            ) {
                Text(
                    text = "Berikutnya",
                    style = RoomLabelStyle,
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Filled.ChevronRight,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 884)
@Composable
private fun MateriReaderPreview() {
    MateriReaderScreen(
        fileName = "Ringkasan Pecahan.pdf",
        currentPage = 3,
        totalPages = 12,
        onBack = {},
        onOpenOriginal = {},
        onPreviousPage = {},
        onNextPage = {},
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "MATEMATIKA · BAB 2",
                        style = RoomCaptionStyle,
                        color = RoomTextSecondary,
                    )
                    Text(
                        text = "Hal. 3",
                        style = RoomCaptionStyle,
                        color = RoomTextSecondary,
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(RoomBorder),
                )
            }
            Text(
                text = "Contoh Pecahan dalam Kehidupan Sehari-hari",
                style = RoomTitleStyle.copy(fontSize = 22.sp, lineHeight = 30.sp),
                color = RoomTextPrimary,
            )
            Text(
                text = "Bayangkan satu buah semangka utuh dipotong menjadi 4 bagian yang sama besar. Jika kamu mengambil 1 bagian untuk dimakan, maka bagian yang kamu ambil bernilai 1/4 (satu per empat).",
                style = RoomBodyStyle,
                color = RoomTextPrimary,
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(RoomBackground, RoundedCornerShape(12.dp))
                    .border(1.dp, RoomBorder, RoundedCornerShape(12.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Visualisasi 1/4 Bagian",
                    style = RoomLabelStyle.copy(fontSize = 14.sp, lineHeight = 19.sp),
                    color = RoomTextPrimary,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("1", "2", "3", "4").forEachIndexed { index, label ->
                        val filled = index == 0
                        val cellShape = RoundedCornerShape(6.dp)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .background(
                                    color = if (filled) RoomPrimaryPressed else RoomPrimarySoft,
                                    shape = cellShape,
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (filled) RoomPrimaryPressed else RoomOutline,
                                    shape = cellShape,
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = label,
                                style = RoomTitleStyle.copy(fontSize = 16.sp, lineHeight = 22.sp),
                                color = if (filled) Color.White else RoomPrimaryPressed,
                            )
                        }
                    }
                }
                Text(
                    text = "1 kotak berwarna hijau tua dari 4 kotak sama besar menunjukkan pecahan 1/4.",
                    style = RoomBodyStyle.copy(fontSize = 15.sp, lineHeight = 22.5.sp),
                    color = RoomTextSecondary,
                )
            }
            Column(
                modifier = Modifier.padding(top = 4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = "Ingat selalu:",
                    style = RoomTitleStyle.copy(fontWeight = FontWeight.Medium, fontSize = 16.sp, lineHeight = 22.sp),
                    color = RoomTextPrimary,
                )
                Text(
                    text = "Pembilang (atas) menunjukkan jumlah bagian yang diambil. Penyebut (bawah) menunjukkan jumlah seluruh bagian yang sama besar.",
                    style = RoomBodyStyle.copy(fontSize = 16.sp, lineHeight = 24.sp),
                    color = RoomTextPrimary,
                )
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(RoomBorder),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Ringkasan Pecahan · Ocula",
                    style = RoomCaptionStyle,
                    color = RoomTextSecondary,
                )
                Text(
                    text = "3 / 12",
                    style = RoomCaptionStyle,
                    color = RoomTextSecondary,
                )
            }
        }
    }
}
