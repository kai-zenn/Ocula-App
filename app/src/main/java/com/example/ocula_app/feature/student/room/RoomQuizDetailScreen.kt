package com.example.ocula_app.feature.student.room

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ocula_app.R
import com.example.ocula_app.ui.theme.Manrope

/**
 * Layar detail kuis sebelum pengerjaan dimulai.
 *
 */
@Composable
internal fun RoomQuizDetailScreen(
    quizTitle: String,
    questionCount: Int,
    statusText: String,
    lastScore: String,
    onBack: () -> Unit,
    onStart: () -> Unit,
) {
    RoomSheetScaffold(
        header = {
            RoomSolidHeader(
                title = quizTitle,
                onBack = onBack,
            )
        },
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 32.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(R.drawable.ill_kuis),
                    contentDescription = null,
                    modifier = Modifier.size(120.dp),
                )
            }

            QuizInfoCard(
                questionCount = questionCount,
                statusText = statusText,
                lastScore = lastScore,
            )

            Text(
                // Break manual disengaja: tanpa ini, bagian "Kamu bisa..." ikut naik ke baris pertama
                // dan kalimat terpotong beda dari desain.
                text = "Pilih satu jawaban untuk setiap soal.\nKamu bisa mencoba lagi kapan saja.",
                style = DescriptionStyle,
                color = RoomTextSecondary,
            )

            Spacer(Modifier.weight(1f))

            RoomPrimaryButton(
                text = "Mulai kuis",
                onClick = onStart,
            )
        }
    }
}

/**
 * Kartu info kuis. Tiga baris dipisah divider tipis 1dp, tanpa divider setelah baris terakhir.
 */
@Composable
private fun QuizInfoCard(
    questionCount: Int,
    statusText: String,
    lastScore: String,
) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color.White)
            .border(1.dp, RoomBorder, shape),
    ) {
        QuizInfoRow(label = "Jumlah soal", value = "$questionCount soal")
        InfoDivider()
        QuizInfoRow(label = "Status", value = statusText)
        InfoDivider()
        QuizInfoRow(
            label = "Skor terakhir",
            value = lastScore,
            valueColor = if (lastScore.isEmptyScore()) RoomTextSecondary else RoomTextPrimary,
        )
    }
}

@Composable
private fun QuizInfoRow(
    label: String,
    value: String,
    valueColor: Color = RoomTextPrimary,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .padding(horizontal = 16.dp)
            // Label dan nilai dibacakan sebagai satu kalimat oleh TalkBack ("Jumlah soal: 5 soal").
            .semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = LabelStyle,
            color = RoomTextSecondary,
        )
        Text(
            text = value,
            style = ValueStyle,
            color = valueColor,
        )
    }
}

@Composable
private fun InfoDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(RoomBorder),
    )
}

/** Nilai kosong ditampilkan dengan warna sekunder. */
private fun String.isEmptyScore(): Boolean = this == "-" || this == "—"

private val LabelStyle = TextStyle(
    fontFamily = Manrope,
    fontWeight = FontWeight.Medium,
    fontSize = 16.sp,
    lineHeight = 24.sp,
)

private val ValueStyle = TextStyle(
    fontFamily = Manrope,
    fontWeight = FontWeight.SemiBold,
    fontSize = 16.sp,
    lineHeight = 24.sp,
)

private val DescriptionStyle = TextStyle(
    fontFamily = Manrope,
    fontWeight = FontWeight.Normal,
    fontSize = 16.sp,
    lineHeight = 24.sp,
)

@Preview(showBackground = true)
@Composable
private fun RoomQuizDetailScreenPreview() {
    RoomQuizDetailScreen(
        quizTitle = "Kuis Pecahan Sederhana",
        questionCount = 5,
        statusText = "Belum dikerjakan",
        lastScore = "—",
        onBack = {},
        onStart = {},
    )
}