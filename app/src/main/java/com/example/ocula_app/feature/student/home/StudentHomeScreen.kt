package com.example.ocula_app.feature.student.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ocula_app.R
import com.example.ocula_app.core.gaze.ui.gazeTarget
import com.example.ocula_app.ui.components.AppButton
import com.example.ocula_app.ui.components.OculaEmptyState
import com.example.ocula_app.ui.components.OculaTextureSheetScreen
import com.example.ocula_app.ui.components.StudentBottomBar
import com.example.ocula_app.feature.student.room.RoomJoinSheetContent
import com.example.ocula_app.ui.components.StudentRootTab
import com.example.ocula_app.ui.theme.Background
import com.example.ocula_app.ui.theme.Error
import com.example.ocula_app.ui.theme.Manrope
import com.example.ocula_app.ui.theme.OculaBody
import com.example.ocula_app.ui.theme.OculaBodyStudent
import com.example.ocula_app.ui.theme.OculaStudentDisplay
import com.example.ocula_app.ui.theme.OculaStudentSection
import com.example.ocula_app.ui.theme.PlusJakartaSans
import com.example.ocula_app.ui.theme.Primary
import com.example.ocula_app.ui.theme.Surface
import com.example.ocula_app.ui.theme.TextPrimary
import com.example.ocula_app.ui.theme.TextSecondary
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import com.example.ocula_app.domain.model.StudentEnrollment
import com.example.ocula_app.domain.model.StudentEnrollmentStatus
import com.example.ocula_app.domain.model.StudentLearningSpace
import com.example.ocula_app.domain.model.StudentSpaceStatus
import com.example.ocula_app.ui.theme.OculaTheme

/**
 * Layar beranda ruang saya: header bertekstur dengan logo dan judul, daftar ruang sebagai kartu,
 * tombol Gabung ruang, dan tampilan state kosong saat belum ada ruang terdaftar.
 * Formulir gabung ruang dibuka sebagai bottom sheet di atas layar ini.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentHomeScreen(
    uiState: StudentHomeUiState,
    showJoinSheet: Boolean,
    onRefresh: () -> Unit,
    onOpenJoinSheet: () -> Unit,
    onDismissJoinSheet: () -> Unit,
    onJoinCodeChanged: (String) -> Unit,
    onJoinSubmit: () -> Unit,
    onOpenSpace: (spaceId: String, enrollmentId: String) -> Unit,
    onDismissError: () -> Unit,
    onNavigateToProfile: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val error = uiState.errorMessage
    val hasSpaces = uiState.spacesWithEnrollment.isNotEmpty()

    Scaffold(
        modifier = modifier,
        containerColor = Background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            StudentBottomBar(
                selected = StudentRootTab.RUANG,
                onRuangClick = {},
                onProfilClick = onNavigateToProfile,
            )
        },
    ) { innerPadding ->
        OculaTextureSheetScreen(
            // Nama pelajar belum tersedia di UiState, jadi judul memakai teks tetap.
            title = "Ruang saya",
            modifier = Modifier.padding(innerPadding),
            headerHeight = 200.dp,
            headerBottomPadding = 24.dp,
            headerTopContent = {
                Image(
                    painter = painterResource(R.drawable.logo_ocula_lockup_white),
                    contentDescription = "Ocula",
                    modifier = Modifier.height(48.dp),
                )
            },
            titleStyle = OculaStudentDisplay,
            applyNavigationInset = false,
        ) {
            if (error != null && hasSpaces) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = error,
                        modifier = Modifier.weight(1f),
                        style = OculaBody.copy(fontSize = 14.sp, lineHeight = 20.sp, color = Error),
                    )
                    TextButton(
                        onClick = onDismissError,
                        modifier = Modifier.gazeTarget { onDismissError() },
                    ) {
                        Text("Tutup")
                    }
                }
            }

            when {
                uiState.isLoading && !hasSpaces -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(color = Primary)
                    }
                }

                !hasSpaces && error != null -> {
                    OculaEmptyState(
                        illustration = R.drawable.ill_ruang_belajar,
                        title = "Ruang belum bisa dimuat",
                        body = error,
                        actionLabel = "Coba lagi",
                        onAction = onRefresh,
                    )
                }

                !hasSpaces -> {
                    StudentEmptyRooms(onJoin = onOpenJoinSheet)
                }

                else -> {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        uiState.spacesWithEnrollment.forEach { item ->
                            StudentRoomCard(
                                name = item.spaceName,
                                subtitle = item.spaceDescription,
                                onClick = { onOpenSpace(item.spaceId, item.enrollmentId) },
                            )
                        }
                    }
                    AppButton(
                        text = "Gabung ruang",
                        onClick = onOpenJoinSheet,
                        leadingIcon = Icons.Rounded.GroupAdd,
                        minHeight = 56.dp,
                    )
                }
            }
        }
    }

    if (showJoinSheet) {
        ModalBottomSheet(
            onDismissRequest = onDismissJoinSheet,
            containerColor = Color.White,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        ) {
            RoomJoinSheetContent(
                code = uiState.joinCodeInput,
                errorMessage = uiState.joinError,
                onCodeChange = onJoinCodeChanged,
                onJoin = onJoinSubmit,
                onClose = onDismissJoinSheet,
            )
        }
    }
}

/** Tampilan state kosong untuk beranda: ilustrasi 120dp, judul, penjelasan, dan tombol Gabung ruang. */
@Composable
private fun StudentEmptyRooms(onJoin: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Image(
            painter = painterResource(R.drawable.empty_s1_ruang),
            contentDescription = null,
            modifier = Modifier.size(120.dp),
        )
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "Belum ada ruang",
                style = OculaStudentSection,
                textAlign = TextAlign.Center,
            )
            Text(
                text = "Gabung ruang dengan kode dari pengajarmu.",
                style = OculaBodyStudent,
                textAlign = TextAlign.Center,
            )
        }
        AppButton(
            text = "Gabung ruang",
            onClick = onJoin,
            minHeight = 56.dp,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun StudentHomeScreenPreview() {
    val sampleSpace1 = StudentSpaceItem(
        space = StudentLearningSpace(
            id = "s1",
            teacherAccountId = "t1",
            name = "Matematika Kelas 10",
            description = "Ruang belajar Matematika Semester 1",
            status = StudentSpaceStatus.ACTIVE,
            createdAt = "",
            updatedAt = "",
        ),
        enrollment = StudentEnrollment(
            id = "e1",
            learningSpaceId = "s1",
            studentAccountId = "st1",
            joinCodeId = null,
            status = StudentEnrollmentStatus.ACTIVE,
            joinedAt = "",
            endedAt = null,
            createdAt = "",
        ),
    )
    val sampleSpace2 = StudentSpaceItem(
        space = StudentLearningSpace(
            id = "s2",
            teacherAccountId = "t1",
            name = "Fisika Dasar",
            description = "Materi dan kuis Fisika Mekanika",
            status = StudentSpaceStatus.ACTIVE,
            createdAt = "",
            updatedAt = "",
        ),
        enrollment = StudentEnrollment(
            id = "e2",
            learningSpaceId = "s2",
            studentAccountId = "st1",
            joinCodeId = null,
            status = StudentEnrollmentStatus.ACTIVE,
            joinedAt = "",
            endedAt = null,
            createdAt = "",
        ),
    )

    OculaTheme {
        StudentHomeScreen(
            uiState = StudentHomeUiState(
                isLoading = false,
                spacesWithEnrollment = listOf(sampleSpace1, sampleSpace2),
            ),
            showJoinSheet = false,
            onRefresh = {},
            onOpenJoinSheet = {},
            onDismissJoinSheet = {},
            onJoinCodeChanged = {},
            onJoinSubmit = {},
            onOpenSpace = { _, _ -> },
            onDismissError = {},
            onNavigateToProfile = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun StudentHomeScreenEmptyPreview() {
    OculaTheme {
        StudentHomeScreen(
            uiState = StudentHomeUiState(
                isLoading = false,
                spacesWithEnrollment = emptyList(),
            ),
            showJoinSheet = false,
            onRefresh = {},
            onOpenJoinSheet = {},
            onDismissJoinSheet = {},
            onJoinCodeChanged = {},
            onJoinSubmit = {},
            onOpenSpace = { _, _ -> },
            onDismissError = {},
            onNavigateToProfile = {},
        )
    }
}
