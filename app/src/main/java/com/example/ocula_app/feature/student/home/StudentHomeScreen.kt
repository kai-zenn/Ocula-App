package com.example.ocula_app.feature.student.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentHomeScreen(
    uiState: StudentHomeUiState,
    onRefresh: () -> Unit,
    onJoinCodeChanged: (String) -> Unit,
    onJoinSubmit: () -> Unit,
    onLeaveSpace: (String) -> Unit,
    onOpenSpace: (String, String) -> Unit,
    onDismissError: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Beranda Siswa",
                        modifier = Modifier.semantics { heading() },
                    )
                },
                actions = {
                    TextButton(onClick = onRefresh, enabled = !uiState.isLoading) {
                        Text("Muat Ulang")
                    }
                }
            )
        },
        modifier = modifier,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Error banner
            if (uiState.errorMessage != null) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = uiState.errorMessage,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f),
                        )
                        TextButton(onClick = onDismissError) {
                            Text("Tutup", color = MaterialTheme.colorScheme.onErrorContainer)
                        }
                    }
                }
            }

            // Form Gabung Ruang Belajar (Kode 6 karakter)
            Card(
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = "Gabung Ruang Belajar",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )

                    OutlinedTextField(
                        value = uiState.joinCodeInput,
                        onValueChange = onJoinCodeChanged,
                        label = { Text("Kode Ruang (6 Karakter)") },
                        enabled = !uiState.isJoining,
                        singleLine = true,
                        isError = uiState.joinError != null,
                        supportingText = {
                            if (uiState.joinError != null) {
                                Text(uiState.joinError, color = MaterialTheme.colorScheme.error)
                            } else {
                                Text("Masukkan kode 6 digit/huruf dari guru")
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Button(
                        onClick = onJoinSubmit,
                        enabled = !uiState.isJoining && uiState.joinCodeInput.isNotBlank(),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        if (uiState.isJoining) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp,
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Text("Gabung")
                    }
                }
            }

            // Daftar Kelas / Ruang Belajar yang Diikuti
            Text(
                text = "Ruang Belajar Saya",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            ) {
                when {
                    uiState.isLoading && uiState.spacesWithEnrollment.isEmpty() -> {
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.Center),
                        )
                    }
                    uiState.spacesWithEnrollment.isEmpty() -> {
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = "Belum ada ruang belajar aktif yang diikuti.",
                                style = MaterialTheme.typography.bodyMedium,
                            )
                            TextButton(onClick = onRefresh) {
                                Text("Coba Muat Ulang")
                            }
                        }
                    }
                    else -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            items(uiState.spacesWithEnrollment, key = { it.enrollmentId }) { item ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Text(
                                            text = item.spaceName,
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold,
                                        )
                                        if (!item.spaceDescription.isNullOrBlank()) {
                                            Text(
                                                text = item.spaceDescription!!,
                                                style = MaterialTheme.typography.bodyMedium,
                                            )
                                        }
                                        Text(
                                            text = "Status: Aktif",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.primary,
                                        )

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            Button(
                                                onClick = { onOpenSpace(item.spaceId, item.enrollmentId) },
                                                modifier = Modifier.weight(1f),
                                            ) {
                                                Text("Buka")
                                            }

                                            OutlinedButton(
                                                onClick = { onLeaveSpace(item.enrollmentId) },
                                                enabled = uiState.leavingEnrollmentId != item.enrollmentId,
                                                modifier = Modifier.weight(1f),
                                            ) {
                                                if (uiState.leavingEnrollmentId == item.enrollmentId) {
                                                    CircularProgressIndicator(
                                                        modifier = Modifier.size(16.dp),
                                                        strokeWidth = 2.dp,
                                                    )
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                }
                                                Text("Keluar")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
