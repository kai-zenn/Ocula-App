package com.example.ocula_app.feature.student.room

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

/**
 * Layar detail kuis sebelum pengerjaan dimulai. Komponen tanpa state (stateless).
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
                Icon(
                    imageVector = Icons.Outlined.Checklist,
                    contentDescription = null,
                    tint = RoomPrimary,
                    modifier = Modifier.size(96.dp),
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                RoomInfoRow(label = "Jumlah soal", value = "$questionCount soal")
                RoomInfoRow(label = "Status", value = statusText)
                RoomInfoRow(label = "Skor terakhir", value = lastScore)
            }
            Text(
                text = "Pilih satu jawaban untuk setiap soal. Kamu bisa mencoba lagi kapan saja.",
                style = RoomBodyStyle,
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

@Composable
private fun RoomInfoRow(
    label: String,
    value: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = RoomBodyStyle,
            color = RoomTextSecondary,
        )
        Text(
            text = value,
            style = RoomBodyStyle,
            color = RoomTextPrimary,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun RoomQuizDetailScreenPreview() {
    RoomQuizDetailScreen(
        quizTitle = "Kuis Aljabar",
        questionCount = 10,
        statusText = "Belum dikerjakan",
        lastScore = "-",
        onBack = {},
        onStart = {}
    )
}
