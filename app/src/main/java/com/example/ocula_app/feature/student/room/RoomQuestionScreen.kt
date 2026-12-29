package com.example.ocula_app.feature.student.room

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.ocula_app.core.gaze.ui.gazeTarget

/**
 * Layar tampilan soal kuis dengan opsi jawaban vertikal dan dialog konfirmasi keluar.
 * Komponen tanpa state (stateless): opsi terpilih dan visibilitas dialog diatur oleh pemanggil.
 */
@Composable
internal fun RoomQuestionScreen(
    quizTitle: String,
    questionNumber: Int,
    totalQuestions: Int,
    questionText: String,
    options: List<RoomOptionUi>,
    selectedKey: String?,
    showExitDialog: Boolean,
    onBack: () -> Unit,
    onCloseRequest: () -> Unit,
    onSelectOption: (String) -> Unit,
    onNext: () -> Unit,
    onDismissExit: () -> Unit,
    onConfirmExit: () -> Unit,
    onOptionBoundsChanged: ((key: String, bounds: Rect) -> Unit)? = null,
) {
    val isLastQuestion = questionNumber >= totalQuestions

    RoomSheetScaffold(
        header = {
            RoomSolidHeader(
                title = quizTitle,
                onBack = onBack,
                trailing = {
                    IconButton(onClick = onCloseRequest, modifier = Modifier.gazeTarget { onCloseRequest() }) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Tutup kuis",
                            tint = Color.White,
                        )
                    }
                },
            )
        },
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Soal $questionNumber dari $totalQuestions",
                    style = RoomBodyStyle,
                    color = RoomTextSecondary,
                )
                Text(
                    text = questionText,
                    style = RoomTitleStyle,
                    color = RoomTextPrimary,
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                options.forEach { option ->
                    RoomOptionRow(
                        option = option,
                        selected = option.key == selectedKey,
                        onClick = { onSelectOption(option.key) },
                        onBoundsChanged = { bounds -> onOptionBoundsChanged?.invoke(option.key, bounds) },
                    )
                }
            }
            Spacer(Modifier.weight(1f))
            RoomPrimaryButton(
                text = if (isLastQuestion) "Kirim jawaban" else "Lanjut",
                onClick = onNext,
                enabled = selectedKey != null,
            )
        }
    }

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = onDismissExit,
            shape = RoundedCornerShape(24.dp),
            containerColor = Color.White,
            title = {
                Text(
                    text = "Keluar dari kuis?",
                    style = RoomTitleStyle,
                    color = RoomTextPrimary,
                )
            },
            text = {
                Text(
                    text = "Kuis belum selesai dan belum dikirim.",
                    style = RoomBodyStyle,
                    color = RoomTextSecondary,
                )
            },
            dismissButton = {
                OutlinedButton(
                    onClick = onDismissExit,
                    border = BorderStroke(1.5.dp, RoomPrimary),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = RoomPrimaryPressed),
                    modifier = Modifier.heightIn(min = 56.dp),
                ) {
                    Text(text = "Batal", style = RoomButtonStyle)
                }
            },
            confirmButton = {
                Button(
                    onClick = onConfirmExit,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RoomError,
                        contentColor = Color.White,
                    ),
                    elevation = null,
                    modifier = Modifier.heightIn(min = 56.dp),
                ) {
                    Text(text = "Keluar", style = RoomButtonStyle)
                }
            },
        )
    }
}

@Composable
private fun RoomOptionRow(
    option: RoomOptionUi,
    selected: Boolean,
    onClick: () -> Unit,
    onBoundsChanged: (Rect) -> Unit = {},
) {
    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 80.dp)
            .onGloballyPositioned { onBoundsChanged(it.boundsInWindow()) },
        shape = RoundedCornerShape(16.dp),
        color = if (selected) RoomPrimarySoft else Color.White,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) RoomPrimary else RoomOutline,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(if (selected) RoomPrimaryPressed else RoomBackground)
                    .border(
                        width = if (selected) 0.dp else 1.dp,
                        color = RoomOutline,
                        shape = CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = option.key,
                    style = RoomSectionStyle,
                    color = if (selected) Color.White else RoomTextPrimary,
                )
            }
            Spacer(Modifier.width(16.dp))
            Text(
                text = option.text,
                style = RoomBodyStyle,
                color = RoomTextPrimary,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun RoomQuestionScreenPreview() {
    RoomQuestionScreen(
        quizTitle = "Kuis Aljabar",
        questionNumber = 1,
        totalQuestions = 10,
        questionText = "Berapakah nilai x dari 2x + 4 = 10?",
        options = listOf(
            RoomOptionUi(key = "A", text = "2"),
            RoomOptionUi(key = "B", text = "3"),
            RoomOptionUi(key = "C", text = "4"),
            RoomOptionUi(key = "D", text = "5")
        ),
        selectedKey = "B",
        showExitDialog = false,
        onBack = {},
        onCloseRequest = {},
        onSelectOption = {},
        onNext = {},
        onDismissExit = {},
        onConfirmExit = {}
    )
}
