package com.example.ocula_app.feature.teacher.spaces

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ocula_app.core.common.AppError
import com.example.ocula_app.core.common.UiState
import com.example.ocula_app.domain.model.LearningSpace
import com.example.ocula_app.domain.model.SpaceStatus

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeacherSpaceDetailScreen(
    viewModel: TeacherSpaceDetailViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToEdit: (String) -> Unit,
    onNavigateToJoinCode: (String) -> Unit,
    onNavigateToStudents: (String) -> Unit,
    onNavigateToSubjects: (String) -> Unit,
    onNavigateToProgress: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isUpdating by viewModel.isUpdating.collectAsStateWithLifecycle()
    val actionError by viewModel.actionError.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Detail Ruang Belajar",
                        modifier = Modifier.semantics { heading() },
                    )
                },
                navigationIcon = {
                    TextButton(onClick = onNavigateBack) {
                        Text("Kembali")
                    }
                },
                actions = {
                    (uiState as? UiState.Content)?.value?.let { space ->
                        TextButton(onClick = { onNavigateToEdit(space.id) }) {
                            Text("Edit")
                        }
                    }
                },
            )
        },
        modifier = modifier,
    ) { innerPadding ->
        when (val state = uiState) {
            is UiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            }
            is UiState.Empty -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("Ruang belajar tidak ditemukan.")
                }
            }
            is UiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = formatErrorMessage(state.error),
                            color = MaterialTheme.colorScheme.error,
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedButton(onClick = { viewModel.loadSpace() }) {
                            Text("Coba Lagi")
                        }
                    }
                }
            }
            is UiState.Content -> {
                val space = state.value
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Card(
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = space.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    modifier = Modifier.weight(1f),
                                )
                                StatusBadge(status = space.status)
                            }

                            if (!space.description.isNullOrBlank()) {
                                Text(
                                    text = space.description,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }

                    if (actionError != null) {
                        Text(
                            text = formatErrorMessage(actionError!!),
                            color = MaterialTheme.colorScheme.error,
                        )
                    }

                    Text(
                        text = "Kelola Ruang Belajar",
                        style = MaterialTheme.typography.titleMedium,
                    )

                    Button(
                        onClick = { onNavigateToJoinCode(space.id) },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Kode Undangan")
                    }

                    Button(
                        onClick = { onNavigateToStudents(space.id) },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Daftar Siswa Terdaftar")
                    }

                    Button(
                        onClick = { onNavigateToSubjects(space.id) },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Mata Pelajaran & Topik")
                    }

                    Button(
                        onClick = { onNavigateToProgress(space.id) },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Progres Kelas")
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedButton(
                        onClick = { viewModel.toggleArchiveStatus() },
                        enabled = !isUpdating,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        if (isUpdating) {
                            CircularProgressIndicator(
                                modifier = Modifier.padding(end = 8.dp),
                            )
                        }
                        Text(
                            text = if (space.status == SpaceStatus.ACTIVE) {
                                "Arsipkan Ruang Belajar"
                            } else {
                                "Aktifkan Ruang Belajar"
                            },
                        )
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
