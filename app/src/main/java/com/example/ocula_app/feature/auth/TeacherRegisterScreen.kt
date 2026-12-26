package com.example.ocula_app.feature.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ocula_app.R
import com.example.ocula_app.core.common.AppError
import com.example.ocula_app.ui.components.AppButton
import com.example.ocula_app.ui.components.AppButtonVariant
import com.example.ocula_app.ui.components.OculaHeaderBackButton
import com.example.ocula_app.ui.components.OculaPasswordToggle
import com.example.ocula_app.ui.components.OculaTextField
import com.example.ocula_app.ui.components.OculaTextureSheetScreen
import com.example.ocula_app.ui.theme.Error
import com.example.ocula_app.ui.theme.OculaCaption
import com.example.ocula_app.ui.theme.OculaTheme
import com.example.ocula_app.ui.theme.OculaTitle

/**
 * Layar daftar pengajar: formulir nama tampilan, email, dan kata sandi dengan pesan galat per bidang.
 */
@Composable
fun TeacherRegisterScreen(
    viewModel: TeacherRegisterViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToLogin: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val displayName by viewModel.displayName.collectAsStateWithLifecycle()
    val email by viewModel.email.collectAsStateWithLifecycle()
    val password by viewModel.password.collectAsStateWithLifecycle()
    val displayNameError by viewModel.displayNameError.collectAsStateWithLifecycle()
    val emailError by viewModel.emailError.collectAsStateWithLifecycle()
    val passwordError by viewModel.passwordError.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()

    TeacherRegisterContent(
        displayName = displayName,
        email = email,
        password = password,
        displayNameError = displayNameError,
        emailError = emailError,
        passwordError = passwordError,
        isLoading = isLoading,
        error = error,
        onDisplayNameChanged = viewModel::onDisplayNameChanged,
        onEmailChanged = viewModel::onEmailChanged,
        onPasswordChanged = viewModel::onPasswordChanged,
        onRegister = viewModel::register,
        onNavigateBack = onNavigateBack,
        onNavigateToLogin = onNavigateToLogin,
        modifier = modifier,
    )
}

@Composable
fun TeacherRegisterContent(
    displayName: String,
    email: String,
    password: String,
    displayNameError: String?,
    emailError: String?,
    passwordError: String?,
    isLoading: Boolean,
    error: AppError?,
    onDisplayNameChanged: (String) -> Unit,
    onEmailChanged: (String) -> Unit,
    onPasswordChanged: (String) -> Unit,
    onRegister: () -> Unit,
    onNavigateBack: () -> Unit,
    onNavigateToLogin: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var passwordVisible by rememberSaveable { mutableStateOf(false) }

    OculaTextureSheetScreen(
        title = "Daftar",
        modifier = modifier,
        headerHeight = 200.dp,
        headerBottomPadding = 48.dp,
        headerTopContent = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                OculaHeaderBackButton(
                    onClick = { if (!isLoading) onNavigateBack() },
                    modifier = Modifier.offset(x = (-12).dp),
                )
                Image(
                    painter = painterResource(R.drawable.logo_ocula_mark_white),
                    contentDescription = "Ocula",
                    modifier = Modifier.size(32.dp),
                )
            }
        },
    ) {
        Text(text = "Buat akun pengajar", style = OculaTitle)

        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            OculaTextField(
                value = displayName,
                onValueChange = onDisplayNameChanged,
                label = "Nama tampilan",
                placeholder = "Masukkan nama",
                enabled = !isLoading,
                isError = displayNameError != null,
                supportingText = displayNameError,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Next,
                ),
            )

            OculaTextField(
                value = email,
                onValueChange = onEmailChanged,
                label = "Email",
                placeholder = "Masukkan email",
                enabled = !isLoading,
                isError = emailError != null,
                supportingText = emailError,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next,
                ),
            )

            OculaTextField(
                value = password,
                onValueChange = onPasswordChanged,
                label = "Kata sandi",
                placeholder = "Masukkan kata sandi",
                enabled = !isLoading,
                isError = passwordError != null,
                supportingText = passwordError ?: "Minimal 8 karakter",
                visualTransformation = if (passwordVisible) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done,
                ),
                trailingContent = {
                    OculaPasswordToggle(
                        visible = passwordVisible,
                        onToggle = { passwordVisible = !passwordVisible },
                    )
                },
            )

            error?.let { appError ->
                Text(
                    text = formatAuthError(appError),
                    style = OculaCaption.copy(color = Error),
                )
            }

            AppButton(
                text = "Buat akun",
                onClick = onRegister,
                enabled = !isLoading,
                isLoading = isLoading,
            )
        }

        AppButton(
            text = "Sudah punya akun? Masuk",
            onClick = onNavigateToLogin,
            variant = AppButtonVariant.SecondaryPrimary,
            enabled = !isLoading,
            minHeight = 48.dp,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun TeacherRegisterScreenPreview() {
    OculaTheme {
        TeacherRegisterContent(
            displayName = "Bapak Guru",
            email = "guru@ocula.app",
            password = "password123",
            displayNameError = null,
            emailError = null,
            passwordError = null,
            isLoading = false,
            error = null,
            onDisplayNameChanged = {},
            onEmailChanged = {},
            onPasswordChanged = {},
            onRegister = {},
            onNavigateBack = {},
            onNavigateToLogin = {},
        )
    }
}
