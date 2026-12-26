package com.example.ocula_app.feature.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ocula_app.R
import com.example.ocula_app.ui.components.AppButton
import com.example.ocula_app.ui.components.OculaHeaderBackButton
import com.example.ocula_app.ui.components.OculaPinKeypad
import com.example.ocula_app.ui.components.OculaTextField
import com.example.ocula_app.ui.components.OculaTextureSheetScreen
import com.example.ocula_app.ui.theme.Error
import com.example.ocula_app.ui.theme.OculaBodyStudent
import com.example.ocula_app.ui.theme.OculaButtonStudent
import com.example.ocula_app.ui.theme.OculaCaption
import com.example.ocula_app.ui.theme.OculaLabelStudent
import com.example.ocula_app.ui.theme.OculaTitle
import com.example.ocula_app.ui.theme.Outline
import com.example.ocula_app.ui.theme.Primary
import com.example.ocula_app.ui.theme.PrimaryPressed
import com.example.ocula_app.ui.theme.Surface
import com.example.ocula_app.ui.theme.TextPrimary

import androidx.compose.ui.tooling.preview.Preview
import com.example.ocula_app.core.common.AppError
import com.example.ocula_app.ui.theme.OculaTheme

/** Panjang PIN siswa untuk autentikasi. */
private const val PIN_LENGTH = 4

/**
 * Layar masuk pelajar: mengumpulkan ID pelajar dan PIN 4 digit dengan keypad numerik besar.
 * Tombol masuk akan aktif setelah 4 digit PIN dimasukkan.
 */
@Composable
fun StudentLoginScreen(
    viewModel: StudentLoginViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToRegister: () -> Unit,
    onUseTouch: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val studentCode by viewModel.studentCode.collectAsStateWithLifecycle()
    val pin by viewModel.pin.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()

    StudentLoginContent(
        studentCode = studentCode,
        pin = pin,
        isLoading = isLoading,
        error = error,
        onStudentCodeChanged = viewModel::onStudentCodeChanged,
        onAppendPinDigit = viewModel::appendPinDigit,
        onBackspacePin = viewModel::backspacePin,
        onLogin = viewModel::login,
        onNavigateBack = onNavigateBack,
        onNavigateToRegister = onNavigateToRegister,
        modifier = modifier,
    )
}

@Composable
fun StudentLoginContent(
    studentCode: String,
    pin: String,
    isLoading: Boolean,
    error: AppError?,
    onStudentCodeChanged: (String) -> Unit,
    onAppendPinDigit: (Char) -> Unit,
    onBackspacePin: () -> Unit,
    onLogin: () -> Unit,
    onNavigateBack: () -> Unit,
    onNavigateToRegister: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var localError by remember { mutableStateOf<String?>(null) }

    val shownError = localError ?: error?.let { formatAuthError(it) }

    OculaTextureSheetScreen(
        title = "Masuk",
        modifier = modifier,
        headerHeight = 200.dp,
        headerBottomPadding = 48.dp,
        headerTopContent = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OculaHeaderBackButton(
                    onClick = { if (!isLoading) onNavigateBack() },
                    buttonSize = 56.dp,
                    modifier = Modifier.offset(x = (-16).dp),
                )
                Image(
                    painter = painterResource(R.drawable.logo_ocula_lockup_white),
                    contentDescription = "Ocula",
                    modifier = Modifier.height(40.dp),
                )
            }
        },
    ) {
        Text(text = "Masuk sebagai pelajar", style = OculaTitle)

        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(R.drawable.ill_siswa),
                contentDescription = null,
                modifier = Modifier.size(96.dp),
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
            OculaTextField(
                value = studentCode,
                onValueChange = {
                    onStudentCodeChanged(it)
                    localError = null
                },
                label = "ID pelajar",
                placeholder = "Masukkan ID pelajar",
                enabled = !isLoading,
                labelStyle = OculaLabelStudent,
                textStyle = OculaBodyStudent.copy(color = TextPrimary),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            )

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(text = "PIN", style = OculaLabelStudent)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics {
                            contentDescription =
                                "${pin.length.coerceAtMost(PIN_LENGTH)} dari $PIN_LENGTH digit PIN dimasukkan"
                        },
                    horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
                ) {
                    repeat(PIN_LENGTH) { index ->
                        PinDot(filled = index < pin.length)
                    }
                }
            }

            OculaPinKeypad(
                onDigitClick = { digit ->
                    localError = null
                    if (!isLoading && pin.length < PIN_LENGTH) {
                        onAppendPinDigit(digit)
                    }
                },
                onBackspaceClick = {
                    localError = null
                    onBackspacePin()
                },
                enabled = !isLoading,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            shownError?.let { message ->
                Text(
                    text = message,
                    style = OculaCaption.copy(color = Error),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            AppButton(
                text = "Masuk",
                onClick = {
                    if (studentCode.isBlank()) {
                        localError = "Masukkan ID pelajar terlebih dahulu."
                    } else {
                        onLogin()
                    }
                },
                enabled = !isLoading && pin.length == PIN_LENGTH,
                isLoading = isLoading,
            )

            TextButton(
                onClick = onNavigateToRegister,
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp),
                colors = ButtonDefaults.textButtonColors(contentColor = PrimaryPressed),
            ) {
                Text(
                    text = "Belum punya akun? Daftar",
                    style = OculaButtonStudent.copy(color = PrimaryPressed),
                )
            }
        }
    }
}

@Composable
private fun PinDot(filled: Boolean) {
    Box(
        modifier = Modifier
            .size(16.dp)
            .clip(CircleShape)
            .background(if (filled) Primary else Surface)
            .border(1.dp, if (filled) Primary else Outline, CircleShape),
    )
}

@Preview(showBackground = true)
@Composable
private fun StudentLoginScreenPreview() {
    OculaTheme {
        StudentLoginContent(
            studentCode = "SISWA123",
            pin = "1234",
            isLoading = false,
            error = null,
            onStudentCodeChanged = {},
            onAppendPinDigit = {},
            onBackspacePin = {},
            onLogin = {},
            onNavigateBack = {},
            onNavigateToRegister = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun StudentLoginScreenErrorPreview() {
    OculaTheme {
        StudentLoginContent(
            studentCode = "SISWA123",
            pin = "12",
            isLoading = false,
            error = AppError.Api(401, "UNAUTHORIZED", "ID Pelajar atau PIN salah."),
            onStudentCodeChanged = {},
            onAppendPinDigit = {},
            onBackspacePin = {},
            onLogin = {},
            onNavigateBack = {},
            onNavigateToRegister = {},
        )
    }
}
