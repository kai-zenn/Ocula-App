package com.example.ocula_app.feature.student.quizz

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ocula_app.R
import com.example.ocula_app.domain.model.StudentQuizVersion
import androidx.compose.ui.geometry.Rect
import com.example.ocula_app.core.gaze.source.GazeSource
import com.example.ocula_app.core.gaze.ui.GazeDwellSelection
import com.example.ocula_app.core.gaze.ui.gazeTarget
import com.example.ocula_app.ui.components.AppButton
import com.example.ocula_app.ui.components.AppButtonVariant
import com.example.ocula_app.ui.components.OculaConfirmDialog
import com.example.ocula_app.ui.components.OculaEmptyState
import com.example.ocula_app.ui.components.OculaTopAppBar
import com.example.ocula_app.feature.student.room.RoomQuizDetailScreen
import com.example.ocula_app.feature.student.room.RoomQuestionScreen
import com.example.ocula_app.feature.student.room.RoomOptionUi
import com.example.ocula_app.ui.theme.Background
import com.example.ocula_app.ui.theme.Error
import com.example.ocula_app.ui.theme.LogoAccentWarm
import com.example.ocula_app.ui.theme.Manrope
import com.example.ocula_app.ui.theme.OculaTheme
import com.example.ocula_app.ui.theme.Outline
import com.example.ocula_app.ui.theme.PlusJakartaSans
import com.example.ocula_app.ui.theme.Surface
import com.example.ocula_app.ui.theme.TextPrimary
import com.example.ocula_app.ui.theme.TextSecondary

/** Warna isian jawaban per huruf untuk pilihan ganda. */
private val AnswerFills = listOf(
    Color(0xFF0B6E66), // A
    Color(0xFF1D4ED8), // B
    Color(0xFF6D28D9), // C
    Color(0xFF92400E), // D
)

/**
 * Layar kuis pelajar: mengelola tampilan detail kuis (sebelum mulai) dan pengerjaan soal kuis (satu soal per layar).
 * Keluar di tengah kuis memerlukan konfirmasi dari pengguna.
 */
@Composable
fun StudentQuizScreen(
    uiState: StudentQuizUiState,
    onBack: () -> Unit,
    onRetryLoad: () -> Unit,
    onStartAttempt: () -> Unit,
    onSelectOption: (questionId: String, optionId: String) -> Unit,
    onPreviousQuestion: () -> Unit,
    onNextQuestion: () -> Unit,
    onSubmitAttempt: () -> Unit,
    onDismissStartError: () -> Unit,
    onDismissSubmitError: () -> Unit,
    onConfirmQuit: () -> Unit,
    onDismissQuit: () -> Unit,
    gazeSource: GazeSource? = null,
    modifier: Modifier = Modifier,
) {
    val version = uiState.quizVersion
    val attempt = uiState.activeAttempt
    val inProgress = attempt != null && attempt.status != "SUBMITTED"

    BackHandler(enabled = inProgress) { onBack() }

    Box(modifier = modifier.fillMaxSize()) {
        when {
            version == null && uiState.isLoadingQuiz -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }

            version == null -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    OculaEmptyState(
                        illustration = R.drawable.ill_kuis,
                        title = "Kuis belum bisa dimuat",
                        body = uiState.quizError.orEmpty().ifBlank { "Kuis tidak ditemukan." },
                        actionLabel = "Coba lagi",
                        onAction = onRetryLoad,
                    )
                }
            }

            !inProgress -> {
                RoomQuizDetailScreen(
                    quizTitle = uiState.quizTitle,
                    questionCount = version.questions.size,
                    statusText = uiState.statusText,
                    lastScore = uiState.lastScore,
                    onBack = onBack,
                    onStart = onStartAttempt,
                )
            }

            else -> {
                val questions = version.questions.sortedBy { it.position }
                val total = questions.size
                val index = uiState.currentQuestionIndex.coerceIn(0, (total - 1).coerceAtLeast(0))
                val currentQuestion = questions.getOrNull(index)
                val optionKeys = listOf("A", "B", "C", "D", "E", "F")
                val options = currentQuestion?.options?.sortedBy { it.position }?.mapIndexed { optIndex, opt ->
                    RoomOptionUi(
                        key = optionKeys.getOrElse(optIndex) { "${optIndex + 1}" },
                        text = opt.contentText,
                    )
                } ?: emptyList()

                val selectedOptionId = currentQuestion?.let { uiState.userAnswers[it.id] }
                val selectedKey = currentQuestion?.options?.firstOrNull { it.id == selectedOptionId }?.let { opt ->
                    val optIndex = currentQuestion.options.indexOf(opt)
                    optionKeys.getOrNull(optIndex)
                }

                val selectByKey: (String) -> Unit = { key ->
                    val optIndex = optionKeys.indexOf(key)
                    val opt = currentQuestion?.options?.sortedBy { it.position }?.getOrNull(optIndex)
                    if (opt != null && currentQuestion != null) {
                        onSelectOption(currentQuestion.id, opt.id)
                    }
                }
                val onNextClick: () -> Unit = {
                    if (index >= total - 1) onSubmitAttempt() else onNextQuestion()
                }

                @Composable
                fun QuestionScreen(onOptionBounds: ((String, Rect) -> Unit)?) {
                    RoomQuestionScreen(
                        quizTitle = uiState.quizTitle,
                        questionNumber = index + 1,
                        totalQuestions = total,
                        questionText = currentQuestion?.promptText ?: "",
                        options = options,
                        selectedKey = selectedKey,
                        showExitDialog = uiState.showQuitDialog,
                        onBack = onBack,
                        onCloseRequest = onBack,
                        onSelectOption = selectByKey,
                        onNext = onNextClick,
                        onDismissExit = onDismissQuit,
                        onConfirmExit = onConfirmQuit,
                        onOptionBoundsChanged = onOptionBounds,
                    )
                }

                if (gazeSource == null) {
                    QuestionScreen(onOptionBounds = null)
                } else {
                    GazeDwellSelection(
                        source = gazeSource,
                        targetKeys = options.map { it.key },
                        enabled = !uiState.isSubmitting && !uiState.showQuitDialog,
                        onTriggered = selectByKey,
                        drawCursor = false,
                    ) { onBounds ->
                        QuestionScreen(onOptionBounds = onBounds)
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailContent(
    version: StudentQuizVersion,
    uiState: StudentQuizUiState,
    onStartAttempt: () -> Unit,
    onDismissStartError: () -> Unit,
) {
    val total = version.questions.size
    val instructions = version.instructions

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Text(
            text = "Ringkasan kuis",
            fontFamily = PlusJakartaSans,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            lineHeight = 28.sp,
            color = TextPrimary,
        )

        InfoRow(label = "Jumlah soal", value = "$total")
        InfoRow(label = "Maksimal percobaan", value = "${version.maxAttempts}")

        if (!instructions.isNullOrBlank()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Instruksi",
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    color = TextPrimary,
                )
                Text(
                    text = instructions,
                    fontFamily = Manrope,
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    color = TextPrimary,
                )
            }
        }

        val startError = uiState.startError
        if (startError != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = startError,
                    modifier = Modifier.weight(1f),
                    fontFamily = Manrope,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = Error,
                )
                TextButton(
                    onClick = onDismissStartError,
                    modifier = Modifier.gazeTarget { onDismissStartError() },
                ) {
                    Text("Tutup")
                }
            }
        }

        AppButton(
            text = "Mulai kuis",
            onClick = onStartAttempt,
            enabled = !uiState.isStarting && total > 0,
            isLoading = uiState.isStarting,
            minHeight = 56.dp,
        )
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            fontFamily = Manrope,
            fontSize = 16.sp,
            lineHeight = 24.sp,
            color = TextSecondary,
        )
        Text(
            text = value,
            fontFamily = PlusJakartaSans,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            lineHeight = 24.sp,
            color = TextPrimary,
        )
    }
}

@Composable
private fun QuestionContent(
    version: StudentQuizVersion,
    uiState: StudentQuizUiState,
    onSelectOption: (questionId: String, optionId: String) -> Unit,
) {
    val questions = version.questions.sortedBy { it.position }
    val total = questions.size
    if (total == 0) {
        Text(
            text = "Kuis ini belum memiliki soal.",
            modifier = Modifier.padding(20.dp),
            fontFamily = Manrope,
            fontSize = 16.sp,
            color = TextPrimary,
        )
        return
    }

    val index = uiState.currentQuestionIndex.coerceIn(0, total - 1)
    val question = questions[index]
    val options = question.options.sortedBy { it.position }
    val selectedOptionId = uiState.userAnswers[question.id]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Soal ${index + 1} dari $total",
                fontFamily = Manrope,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = TextSecondary,
            )
            LinearProgressIndicator(
                progress = { (index + 1f) / total },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = LogoAccentWarm,
                trackColor = Outline,
            )
        }

        Text(
            text = question.promptText,
            fontFamily = PlusJakartaSans,
            fontWeight = FontWeight.SemiBold,
            fontSize = 20.sp,
            lineHeight = 28.sp,
            color = TextPrimary,
        )

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            options.forEachIndexed { optionIndex, option ->
                AnswerRow(
                    letter = ('A' + optionIndex).toString(),
                    text = option.contentText,
                    fill = AnswerFills[optionIndex % AnswerFills.size],
                    selected = selectedOptionId == option.id,
                    enabled = !uiState.isSubmitting,
                    onClick = { onSelectOption(question.id, option.id) },
                )
            }
        }
    }
}

@Composable
private fun AnswerRow(
    letter: String,
    text: String,
    fill: Color,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 64.dp)
            .clip(shape)
            .background(fill)
            .border(
                width = if (selected) 4.dp else 0.dp,
                color = if (selected) Color.White else Color.Transparent,
                shape = shape,
            )
            .selectable(
                selected = selected,
                enabled = enabled,
                role = Role.RadioButton,
                onClick = onClick,
            )
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = letter,
            fontFamily = PlusJakartaSans,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = Color.White,
        )
        Text(
            text = text,
            modifier = Modifier.weight(1f),
            fontFamily = Manrope,
            fontWeight = FontWeight.SemiBold,
            fontSize = 17.sp,
            lineHeight = 24.sp,
            color = Color.White,
        )
        if (selected) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}

@Composable
private fun QuestionBottomBar(
    index: Int,
    total: Int,
    answeredAll: Boolean,
    currentAnswered: Boolean,
    isSubmitting: Boolean,
    submitError: String?,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onSubmit: () -> Unit,
    onDismissSubmitError: () -> Unit,
) {
    val isLast = index == total - 1

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Surface)
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (submitError != null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = submitError,
                    modifier = Modifier.weight(1f),
                    fontFamily = Manrope,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = Error,
                )
                TextButton(
                    onClick = onDismissSubmitError,
                    modifier = Modifier.gazeTarget { onDismissSubmitError() },
                ) {
                    Text("Tutup")
                }
            }
        }

        if (isLast && !answeredAll) {
            Text(
                text = "Pilih jawaban untuk semua soal dahulu.",
                fontFamily = Manrope,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = TextSecondary,
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (index > 0) {
                AppButton(
                    text = "Sebelumnya",
                    onClick = onPrevious,
                    variant = AppButtonVariant.SecondaryPrimary,
                    enabled = !isSubmitting,
                    minHeight = 56.dp,
                    fillMaxWidth = false,
                )
            }
            if (isLast) {
                AppButton(
                    text = "Kirim jawaban",
                    onClick = onSubmit,
                    modifier = Modifier.weight(1f),
                    enabled = answeredAll && !isSubmitting,
                    isLoading = isSubmitting,
                    minHeight = 56.dp,
                )
            } else {
                AppButton(
                    text = "Lanjut",
                    onClick = onNext,
                    modifier = Modifier.weight(1f),
                    enabled = currentAnswered,
                    minHeight = 56.dp,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun StudentQuizScreenPreview() {
    OculaTheme {
        StudentQuizScreen(
            uiState = StudentQuizUiState(
                isLoadingQuiz = false,
                quizVersion = StudentQuizVersion(
                    id = "v1",
                    quizId = "q1",
                    versionNumber = 1,
                    instructions = "Jawablah soal-soal berikut dengan teliti.",
                    maxAttempts = 3,
                    questions = emptyList(),
                ),
            ),
            onBack = {},
            onRetryLoad = {},
            onStartAttempt = {},
            onSelectOption = { _, _ -> },
            onPreviousQuestion = {},
            onNextQuestion = {},
            onSubmitAttempt = {},
            onDismissStartError = {},
            onDismissSubmitError = {},
            onConfirmQuit = {},
            onDismissQuit = {},
        )
    }
}
