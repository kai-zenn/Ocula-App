package com.example.ocula_app.feature.student.result

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ocula_app.domain.model.QuizAttemptResult
import com.example.ocula_app.feature.student.room.RoomBodyStyle
import com.example.ocula_app.feature.student.room.RoomEmptyState
import com.example.ocula_app.feature.student.room.RoomLexend
import com.example.ocula_app.feature.student.room.RoomPrimary
import com.example.ocula_app.feature.student.room.RoomPrimaryButton
import com.example.ocula_app.feature.student.room.RoomSheetScaffold
import com.example.ocula_app.feature.student.room.RoomSolidHeader
import com.example.ocula_app.feature.student.room.RoomTextPrimary
import com.example.ocula_app.feature.student.room.RoomTextSecondary
import java.math.BigDecimal

private val ScoreStyle = TextStyle(
    fontFamily = RoomLexend,
    fontWeight = FontWeight.SemiBold,
    fontSize = 48.sp,
    lineHeight = 56.sp,
)

/**
 * Layar hasil kuis (S7): skor di tengah lembar putih dan tombol kembali ke kuis.
 *
 * Catatan: riwayat percobaan (onLoadHistory) tidak ditampilkan karena desain S7 tidak memuatnya.
 * Parameter tetap dipertahankan agar Route dan ViewModel tidak perlu diubah.
 */
@Composable
fun StudentQuizResultScreen(
    uiState: StudentQuizResultUiState,
    onNavigateToSubjects: () -> Unit,
    onLoadHistory: () -> Unit,
    onRetryDetail: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val attempt = uiState.attemptResult
    Box(modifier = modifier.fillMaxSize()) {
        RoomSheetScaffold(
            header = {
                RoomSolidHeader(title = "Hasil", onBack = onNavigateToSubjects)
            },
            sheetContent = {
                when {
                    uiState.isLoadingDetail && attempt == null -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = RoomPrimary)
                        }
                    }

                    uiState.detailError != null && attempt == null -> {
                        RoomEmptyState(
                            title = "Hasil belum bisa dimuat",
                            body = uiState.detailError.orEmpty(),
                            modifier = Modifier.weight(1f),
                        )
                        RoomPrimaryButton(
                            text = "Coba lagi",
                            onClick = onRetryDetail,
                            modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 24.dp),
                        )
                    }

                    attempt != null -> {
                        val scoreText = attempt.score?.stripTrailingZeros()?.toPlainString() ?: "-"
                        val scoreCaption = when {
                            attempt.score == null -> "Belum dinilai"
                            attempt.maxScore != null ->
                                "dari ${attempt.maxScore.stripTrailingZeros().toPlainString()} poin"
                            else -> "Nilai kuis"
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 20.dp, vertical = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Text(
                                text = scoreText,
                                style = ScoreStyle,
                                color = RoomTextPrimary,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = scoreCaption,
                                style = RoomBodyStyle,
                                color = RoomTextSecondary,
                                textAlign = TextAlign.Center,
                            )
                        }

                        RoomPrimaryButton(
                            text = "Kembali ke kuis",
                            onClick = onNavigateToSubjects,
                            modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 24.dp),
                        )
                    }

                    else -> {}
                }
            },
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun StudentQuizResultScreenPreview() {
    StudentQuizResultScreen(
        uiState = StudentQuizResultUiState(
            isLoadingDetail = false,
            attemptResult = QuizAttemptResult(
                id = "att1",
                enrollmentId = "e1",
                quizVersionId = "v1",
                attemptNumber = 1,
                clientAttemptId = "c1",
                status = "SUBMITTED",
                score = BigDecimal(85),
                maxScore = BigDecimal(100),
                startedAt = "",
                submittedAt = "",
            ),
        ),
        onNavigateToSubjects = {},
        onLoadHistory = {},
        onRetryDetail = {},
    )
}
