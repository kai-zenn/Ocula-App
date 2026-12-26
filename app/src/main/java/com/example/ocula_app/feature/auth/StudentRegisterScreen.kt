package com.example.ocula_app.feature.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

import androidx.compose.ui.tooling.preview.Preview
import com.example.ocula_app.core.common.AppError
import com.example.ocula_app.ui.theme.OculaTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentRegisterScreen(
    viewModel: StudentRegisterViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToLogin: () -> Unit,
    onUseTouch: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val displayName by viewModel.displayName.collectAsStateWithLifecycle()
    val studentCode by viewModel.studentCode.collectAsStateWithLifecycle()
    val pin by viewModel.pin.collectAsStateWithLifecycle()
    val displayNameError by viewModel.displayNameError.collectAsStateWithLifecycle()
    val studentCodeError by viewModel.studentCodeError.collectAsStateWithLifecycle()
    val pinError by viewModel.pinError.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()

    StudentRegisterContent(
        displayName = displayName,
        studentCode = studentCode,
        pin = pin,
        displayNameError = displayNameError,
        studentCodeError = studentCodeError,
        pinError = pinError,
        isLoading = isLoading,
        error = error,
        onDisplayNameChanged = viewModel::onDisplayNameChanged,
        onStudentCodeChanged = viewModel::onStudentCodeChanged,
        onPinChanged = viewModel::onPinChanged,
        onAppendPinDigit = viewModel::appendPinDigit,
        onBackspacePin = viewModel::backspacePin,
        onClearPin = viewModel::clearPin,
        onRegister = viewModel::register,
        onNavigateBack = onNavigateBack,
        onNavigateToLogin = onNavigateToLogin,
        onUseTouch = onUseTouch,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentRegisterContent(
    displayName: String,
    studentCode: String,
    pin: String,
    displayNameError: String?,
    studentCodeError: String?,
    pinError: String?,
    isLoading: Boolean,
    error: AppError?,
    onDisplayNameChanged: (String) -> Unit,
    onStudentCodeChanged: (String) -> Unit,
    onPinChanged: (String) -> Unit,
    onAppendPinDigit: (Char) -> Unit,
    onBackspacePin: () -> Unit,
    onClearPin: () -> Unit,
    onRegister: () -> Unit,
    onNavigateBack: () -> Unit,
    onNavigateToLogin: () -> Unit,
    onUseTouch: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Daftar Akun Siswa",
                        modifier = Modifier.semantics { heading() },
                    )
                },
                navigationIcon = {
                    TextButton(
                        onClick = { if (!isLoading) onNavigateBack() },
                        enabled = !isLoading,
                    ) {
                        Text("Kembali")
                    }
                },
                actions = {
                    TextButton(
                        onClick = onUseTouch,
                        enabled = !isLoading,
                    ) {
                        Text("Mode sentuh")
                    }
                },
            )
        },
        modifier = modifier,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            OutlinedTextField(
                value = displayName,
                onValueChange = onDisplayNameChanged,
                label = { Text("Nama Lengkap / Tampilan") },
                enabled = !isLoading,
                supportingText = { displayNameError?.let { Text(it, color = MaterialTheme.colorScheme.error) } },
                isError = displayNameError != null,
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedTextField(
                value = studentCode,
                onValueChange = onStudentCodeChanged,
                label = { Text("Kode Siswa") },
                enabled = !isLoading,
                supportingText = { studentCodeError?.let { Text(it, color = MaterialTheme.colorScheme.error) } ?: Text("Bebas (huruf besar & angka, maks. 40)") },
                isError = studentCodeError != null,
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedTextField(
                value = pin,
                onValueChange = onPinChanged,
                label = { Text("PIN (4-8 Angka)") },
                enabled = !isLoading,
                supportingText = { pinError?.let { Text(it, color = MaterialTheme.colorScheme.error) } },
                isError = pinError != null,
                visualTransformation = PasswordVisualTransformation(),
                readOnly = true,
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            if (error != null) {
                Text(
                    text = formatAuthError(error),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }

            // Keypad numerik besar ramah aksesibilitas
            AccessibleNumericKeypad(
                onDigitClick = onAppendPinDigit,
                onBackspaceClick = onBackspacePin,
                onClearClick = onClearPin,
                enabled = !isLoading,
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = onRegister,
                enabled = !isLoading && displayName.isNotBlank() && studentCode.isNotBlank() && pin.length in 4..8,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp), // Target tombol besar
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                }
                Text("Daftar Akun Siswa", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }

            TextButton(
                onClick = onNavigateToLogin,
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
            ) {
                Text("Sudah punya akun? Masuk Siswa")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun StudentRegisterScreenPreview() {
    OculaTheme {
        StudentRegisterContent(
            displayName = "Budi Santoso",
            studentCode = "SISWA123",
            pin = "1234",
            displayNameError = null,
            studentCodeError = null,
            pinError = null,
            isLoading = false,
            error = null,
            onDisplayNameChanged = {},
            onStudentCodeChanged = {},
            onPinChanged = {},
            onAppendPinDigit = {},
            onBackspacePin = {},
            onClearPin = {},
            onRegister = {},
            onNavigateBack = {},
            onNavigateToLogin = {},
            onUseTouch = {},
        )
    }
}
