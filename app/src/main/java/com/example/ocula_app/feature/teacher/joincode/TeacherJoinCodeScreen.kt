package com.example.ocula_app.feature.teacher.joincode

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ocula_app.core.common.AppError
import com.example.ocula_app.ui.components.OculaOutlinedButton
import com.example.ocula_app.ui.components.OculaPrimaryButton
import com.example.ocula_app.ui.components.OculaSolidSheetScreen
import com.example.ocula_app.ui.theme.Error
import com.example.ocula_app.ui.theme.Lexend
import com.example.ocula_app.ui.theme.OculaBody
import com.example.ocula_app.ui.theme.OculaCaption
import com.example.ocula_app.ui.theme.OculaTheme
import com.example.ocula_app.ui.theme.Outline
import com.example.ocula_app.ui.theme.PrimaryPressed
import com.example.ocula_app.ui.theme.Surface as SurfaceColor
import com.example.ocula_app.ui.theme.TextPrimary
import com.example.ocula_app.ui.theme.TextSecondary
import kotlinx.coroutines.delay

// Layar T4 Kode gabung, mengikuti HTML Stitch code_206d04.html dan screenshot.
// Kode hanya dikembalikan API saat dibuat, jadi layar ini menampilkan kode dari sesi ini.

private val CodeStyle = TextStyle(
    fontFamily = Lexend,
    fontWeight = FontWeight.SemiBold,
    fontSize = 32.sp,
    lineHeight = 40.sp,
    letterSpacing = 4.sp,
    color = TextPrimary,
)

@Composable
fun TeacherJoinCodeScreen(
    viewModel: TeacherJoinCodeViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val currentCode by viewModel.currentCode.collectAsStateWithLifecycle()
    val isCreating by viewModel.isCreating.collectAsStateWithLifecycle()
    val createError by viewModel.createError.collectAsStateWithLifecycle()
    val clipboard = LocalClipboardManager.current
    var showCopied by remember { mutableStateOf(false) }

    LaunchedEffect(showCopied) {
        if (showCopied) {
            delay(2500)
            showCopied = false
        }
    }

    JoinCodeContent(
        code = currentCode,
        isCreating = isCreating,
        createError = createError?.let(::formatErrorMessage),
        showCopied = showCopied,
        onBack = onNavigateBack,
        onCopy = {
            currentCode?.let {
                clipboard.setText(AnnotatedString(it))
                showCopied = true
            }
        },
        onRegenerate = viewModel::regenerateCode,
        modifier = modifier,
    )
}

@Composable
private fun JoinCodeContent(
    code: String?,
    isCreating: Boolean,
    createError: String?,
    showCopied: Boolean,
    onBack: () -> Unit,
    onCopy: () -> Unit,
    onRegenerate: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier) {
        OculaSolidSheetScreen(
            title = "Kode gabung",
            onBack = onBack,
            scrollable = false,
        ) {
            val cardShape = RoundedCornerShape(16.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(cardShape)
                    .background(SurfaceColor)
                    .border(1.dp, Outline, cardShape)
                    .padding(horizontal = 24.dp, vertical = 32.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = code ?: "-",
                    style = CodeStyle,
                    textAlign = TextAlign.Center,
                )
            }

            Text(
                text = if (code != null) {
                    "Bagikan kode ini ke pelajar yang ingin bergabung."
                } else {
                    "Kode hanya ditampilkan saat dibuat. Buat kode baru untuk membagikannya."
                },
                style = OculaBody.copy(color = TextSecondary),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )

            if (createError != null) {
                Text(
                    text = createError,
                    style = OculaCaption.copy(color = Error),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OculaPrimaryButton(
                    text = "Salin kode",
                    onClick = onCopy,
                    enabled = code != null,
                    icon = Icons.Rounded.ContentCopy,
                )
                OculaOutlinedButton(
                    text = "Buat kode baru",
                    onClick = onRegenerate,
                    enabled = !isCreating,
                    icon = Icons.Rounded.Refresh,
                    borderColor = PrimaryPressed,
                    contentColor = PrimaryPressed,
                )
            }
        }

        if (showCopied) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 20.dp, vertical = 24.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(TextPrimary)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                Text(text = "Kode disalin", style = OculaBody.copy(color = Color.White))
            }
        }
    }
}

private fun formatErrorMessage(error: AppError): String {
    return when (error) {
        AppError.Network -> "Gagal terhubung ke jaringan."
        AppError.Timeout -> "Koneksi waktu habis."
        is AppError.Api -> error.message
        AppError.Unexpected -> "Terjadi kesalahan tidak terduga."
    }
}

@Preview(name = "T4 Kode gabung", showBackground = true)
@Composable
private fun TeacherJoinCodePreview() {
    OculaTheme {
        JoinCodeContent(
            code = "A7K-93XQ",
            isCreating = false,
            createError = null,
            showCopied = false,
            onBack = {},
            onCopy = {},
            onRegenerate = {},
        )
    }
}
