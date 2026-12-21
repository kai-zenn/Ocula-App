package com.example.ocula_app.feature.teacher.joincode

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ocula_app.core.common.AppError
import com.example.ocula_app.core.common.UiState
import com.example.ocula_app.domain.model.JoinCode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeacherJoinCodeScreen(
    viewModel: TeacherJoinCodeViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val showOnceCode by viewModel.showOnceCode.collectAsStateWithLifecycle()
    val isCreating by viewModel.isCreating.collectAsStateWithLifecycle()
    val createError by viewModel.createError.collectAsStateWithLifecycle()
    val revokingCodeId by viewModel.revokingCodeId.collectAsStateWithLifecycle()

    var showCreateDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Kode Undangan",
                        modifier = Modifier.semantics { heading() },
                    )
                },
                navigationIcon = {
                    TextButton(onClick = onNavigateBack) {
                        Text("Kembali")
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
                .padding(horizontal = 16.dp),
        ) {
            Button(
                onClick = { showCreateDialog = true },
                enabled = !isCreating,
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            ) {
                if (isCreating) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.padding(end = 8.dp),
                    )
                }
                Text("Buat Kode Undangan Baru")
            }

            if (createError != null) {
                Text(
                    text = formatErrorMessage(createError!!),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(bottom = 8.dp),
                )
            }

            when (val state = uiState) {
                is UiState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator()
                    }
                }
                is UiState.Empty -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Belum ada kode undangan.",
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    }
                }
                is UiState.Error -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = formatErrorMessage(state.error),
                                color = MaterialTheme.colorScheme.error,
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedButton(onClick = { viewModel.loadJoinCodes() }) {
                                Text("Coba Lagi")
                            }
                        }
                    }
                }
                is UiState.Content -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize().padding(bottom = 16.dp),
                    ) {
                        items(state.value, key = { it.id }) { item ->
                            JoinCodeCard(
                                joinCode = item,
                                isRevoking = revokingCodeId == item.id,
                                onRevoke = { viewModel.revokeJoinCode(item.id) },
                            )
                        }
                    }
                }
            }
        }
    }

    // Create Options Dialog
    if (showCreateDialog) {
        CreateJoinCodeDialog(
            onDismiss = { showCreateDialog = false },
            onCreate = { maxUses ->
                showCreateDialog = false
                viewModel.createJoinCode(maxUses = maxUses)
            },
        )
    }

    // Show-Once Dialog when new join code is generated
    if (showOnceCode != null) {
        ShowOnceCodeDialog(
            code = showOnceCode!!,
            onDismiss = { viewModel.dismissShowOnceCode() },
        )
    }
}

@Composable
private fun CreateJoinCodeDialog(
    onDismiss: () -> Unit,
    onCreate: (maxUses: Int?) -> Unit,
) {
    var maxUsesText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Buat Kode Undangan") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Masukkan batas pemakaian opsional:")
                OutlinedTextField(
                    value = maxUsesText,
                    onValueChange = { maxUsesText = it.filter { char -> char.isDigit() } },
                    label = { Text("Batas Maksimal Penggunaan") },
                    placeholder = { Text("Kosongkan untuk tanpa batas") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val maxUses = maxUsesText.toIntOrNull()
                    onCreate(maxUses)
                },
            ) {
                Text("Buat Kode")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        },
    )
}

@Composable
private fun ShowOnceCodeDialog(
    code: String,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Kode Undangan Berhasil Dibuat") },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "Catat atau berikan kode ini kepada siswa sekarang. Kode ini HANYA DITAMPILKAN SEKALI:",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = MaterialTheme.shapes.medium,
                        )
                        .padding(16.dp),
                ) {
                    Text(
                        text = code,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 4.sp,
                        ),
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Saya Sudah Catat Kode Ini")
            }
        },
    )
}

@Composable
private fun JoinCodeCard(
    joinCode: JoinCode,
    isRevoking: Boolean,
    onRevoke: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isRevoked = joinCode.revokedAt != null

    Card(
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isRevoked) {
                MaterialTheme.colorScheme.surfaceVariant
            } else {
                MaterialTheme.colorScheme.surface
            },
        ),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "ID: ${joinCode.id.take(8)}...",
                    style = MaterialTheme.typography.titleMedium,
                )
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (isRevoked) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.secondaryContainer,
                    ),
                ) {
                    Text(
                        text = if (isRevoked) "Dicabut" else "Aktif",
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }

            val maxUsesLabel = if (joinCode.maxUses != null) "${joinCode.maxUses}" else "Tanpa Batas"
            Text(
                text = "Penggunaan: ${joinCode.usageCount} / $maxUsesLabel",
                style = MaterialTheme.typography.bodyMedium,
            )

            if (!joinCode.expiresAt.isNullOrBlank()) {
                Text(
                    text = "Berlaku hingga: ${joinCode.expiresAt}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            if (!isRevoked) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    OutlinedButton(
                        onClick = onRevoke,
                        enabled = !isRevoking,
                    ) {
                        if (isRevoking) {
                            CircularProgressIndicator(
                                modifier = Modifier.padding(end = 8.dp),
                            )
                        }
                        Text("Cabut Kode", color = MaterialTheme.colorScheme.error)
                    }
                }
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
