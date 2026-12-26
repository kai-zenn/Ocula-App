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
 * Layar masuk pengajar: header bertekstur, kolom input email dan kata sandi,
 * pesan galat autentikasi, serta tombol menuju pendaftaran akun baru.
 */
@Composable
fun TeacherLoginScreen(
    viewModel: TeacherLoginViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToRegister: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val email by viewModel.email.collectAsStateWithLifecycle()
    val password by viewModel.password.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()

    TeacherLoginContent(
        email = email,
        password = password,
        isLoading = isLoading,
        error = error,
        onEmailChanged = viewModel::onEmailChanged,
        onPasswordChanged = viewModel::onPasswordChanged,
        onLogin = viewModel::login,
        onNavigateBack = onNavigateBack,
        onNavigateToRegister = onNavigateToRegister,
        modifier = modifier,
    )
}

@Composable
fun TeacherLoginContent(
    email: String,
    password: String,
    isLoading: Boolean,
    error: AppError?,
    onEmailChanged: (String) -> Unit,
    onPasswordChanged: (String) -> Unit,
    onLogin: () -> Unit,
    onNavigateBack: () -> Unit,
    onNavigateToRegister: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var passwordVisible by rememberSaveable { mutableStateOf(false) }

    OculaTextureSheetScreen(
        title = "Masuk",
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
        Text(text = "Masuk sebagai pengajar", style = OculaTitle)

        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            OculaTextField(
                value = email,
                onValueChange = onEmailChanged,
                label = "Email",
                placeholder = "Masukkan email",
                enabled = !isLoading,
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
                text = "Masuk",
                onClick = onLogin,
                enabled = !isLoading && email.isNotBlank() && password.isNotBlank(),
                isLoading = isLoading,
            )
        }

        AppButton(
            text = "Buat akun baru",
            onClick = onNavigateToRegister,
            variant = AppButtonVariant.SecondaryPrimary,
            enabled = !isLoading,
            minHeight = 48.dp,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun TeacherLoginScreenPreview() {
    OculaTheme {
        TeacherLoginContent(
            email = "guru@ocula.app",
            password = "password123",
            isLoading = false,
            error = null,
            onEmailChanged = {},
            onPasswordChanged = {},
            onLogin = {},
            onNavigateBack = {},
            onNavigateToRegister = {},
        )
    }
}
