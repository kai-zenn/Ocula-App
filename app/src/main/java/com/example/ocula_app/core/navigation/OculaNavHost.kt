package com.example.ocula_app.core.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.ocula_app.domain.model.SessionState
import com.example.ocula_app.domain.model.SignOutReason
import kotlinx.serialization.SerializationException

@Composable
fun OculaNavHost(
    sessionState: SessionState,
    onRestoreRetry: () -> Unit,
    onLogout: () -> Unit = {},
    onUseTouch: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    SessionGate(
        sessionState = sessionState,
        onRestoreRetry = onRestoreRetry,
    ) { destination, signOutReason, retryAction ->
        // key(destination) mengganti NavController & membersihkan back stack saat graph berubah,
        // namun tetap menjaga state & route saat rotasi layar.
        key(destination) {
            val navController = rememberNavController()
            val startGraph: OculaRoute = when (destination) {
                GateDestination.AUTH_ROLE_SELECTION,
                GateDestination.AUTH_UNREACHABLE,
                    -> OculaRoute.AuthGraph
                GateDestination.TEACHER -> OculaRoute.TeacherGraph
                GateDestination.STUDENT -> OculaRoute.StudentGraph
                GateDestination.RESTORING -> OculaRoute.AuthGraph
            }

            NavHost(
                navController = navController,
                startDestination = startGraph,
                modifier = modifier,
            ) {
                when (destination) {
                    GateDestination.AUTH_ROLE_SELECTION -> {
                        navigation<OculaRoute.AuthGraph>(
                            startDestination = OculaRoute.RoleSelection,
                        ) {
                            authDestinations(
                                navController = navController,
                                signOutReason = signOutReason,
                                onRestoreRetry = retryAction,
                            )
                        }
                    }

                    GateDestination.AUTH_UNREACHABLE -> {
                        navigation<OculaRoute.AuthGraph>(
                            startDestination = OculaRoute.Unreachable,
                        ) {
                            authDestinations(
                                navController = navController,
                                signOutReason = signOutReason,
                                onRestoreRetry = retryAction,
                            )
                        }
                    }

                    GateDestination.TEACHER -> {
                        teacherGraph(
                            navController = navController,
                            onLogout = onLogout,
                        )
                    }

                    GateDestination.STUDENT -> {
                        studentGraph(
                            navController = navController,
                            onLogout = onLogout,
                            onUseTouch = onUseTouch,
                        )
                    }

                    GateDestination.RESTORING -> Unit
                }
            }
        }
    }
}

private fun NavGraphBuilder.authDestinations(
    navController: NavController,
    signOutReason: SignOutReason,
    onRestoreRetry: () -> Unit,
) {
    composable<OculaRoute.RoleSelection> {
        val notice = signOutNoticeMessage(signOutReason)
        OculaPlaceholderScreen(
            title = "Pilih Peran",
            detail = notice ?: "AuthGraph · RoleSelection",
            isStudent = false,
            onBack = null,
            onUseTouch = {},
        ) {
            Button(onClick = { navController.navigate(OculaRoute.TeacherLogin) }) {
                Text("Masuk sebagai Guru")
            }
            Button(onClick = { navController.navigate(OculaRoute.TeacherRegister) }) {
                Text("Daftar Akun Guru")
            }
            Button(onClick = { navController.navigate(OculaRoute.StudentLogin) }) {
                Text("Masuk sebagai Siswa")
            }
            Button(onClick = { navController.navigate(OculaRoute.StudentRegister) }) {
                Text("Daftar Akun Siswa")
            }
        }
    }

    composable<OculaRoute.TeacherLogin> {
        OculaPlaceholderScreen(
            title = "Masuk Guru",
            detail = "AuthGraph · TeacherLogin",
            isStudent = false,
            onBack = { navController.popBackStack() },
            onUseTouch = {},
        )
    }

    composable<OculaRoute.TeacherRegister> {
        OculaPlaceholderScreen(
            title = "Daftar Guru",
            detail = "AuthGraph · TeacherRegister",
            isStudent = false,
            onBack = { navController.popBackStack() },
            onUseTouch = {},
        )
    }

    composable<OculaRoute.StudentLogin> {
        OculaPlaceholderScreen(
            title = "Masuk Siswa",
            detail = "AuthGraph · StudentLogin",
            isStudent = true,
            onBack = { navController.popBackStack() },
            onUseTouch = {},
        )
    }

    composable<OculaRoute.StudentRegister> {
        OculaPlaceholderScreen(
            title = "Daftar Siswa",
            detail = "AuthGraph · StudentRegister",
            isStudent = true,
            onBack = { navController.popBackStack() },
            onUseTouch = {},
        )
    }

    composable<OculaRoute.Unreachable> {
        OculaPlaceholderScreen(
            title = "Koneksi Terputus",
            detail = "Tidak dapat terhubung ke server.",
            isStudent = false,
            onBack = null,
            onUseTouch = {},
        ) {
            Button(onClick = onRestoreRetry) {
                Text("Coba Lagi")
            }
            TextButton(
                onClick = {
                    navController.navigate(OculaRoute.RoleSelection) {
                        popUpTo<OculaRoute.Unreachable> { inclusive = true }
                        launchSingleTop = true
                    }
                },
            ) {
                Text("Kembali ke Pilih Peran")
            }
        }
    }
}

private fun NavGraphBuilder.teacherGraph(
    navController: NavController,
    onLogout: () -> Unit,
) {
    navigation<OculaRoute.TeacherGraph>(
        startDestination = OculaRoute.TeacherHome,
    ) {
        composable<OculaRoute.TeacherHome> {
            OculaPlaceholderScreen(
                title = "Beranda Guru",
                detail = "TeacherGraph · TeacherHome",
                isStudent = false,
                onBack = null,
                onUseTouch = {},
            ) {
                Button(onClick = { navController.navigate(OculaRoute.TeacherSpaces) }) {
                    Text("Daftar Ruang Belajar")
                }
                Button(onClick = { navController.navigate(OculaRoute.TeacherSpaceEdit()) }) {
                    Text("Buat Ruang Belajar")
                }
                TextButton(onClick = onLogout) {
                    Text("Keluar")
                }
            }
        }

        composable<OculaRoute.TeacherSpaces> {
            OculaPlaceholderScreen(
                title = "Ruang Belajar",
                detail = "TeacherGraph · TeacherSpaces",
                isStudent = false,
                onBack = { navController.popBackStack() },
                onUseTouch = {},
            ) {
                Button(onClick = { navController.navigate(OculaRoute.TeacherSpaceEdit()) }) {
                    Text("Buat Ruang Belajar")
                }
            }
        }

        composable<OculaRoute.TeacherSpaceEdit> { entry ->
            val route = entry.safeRouteOrNull<OculaRoute.TeacherSpaceEdit>()
            if (route == null) {
                InvalidRouteRedirect { navController.resetTo(OculaRoute.TeacherHome) }
                return@composable
            }
            OculaPlaceholderScreen(
                title = if (route.spaceId == null) "Buat Ruang Belajar" else "Edit Ruang Belajar",
                detail = "spaceId=${route.spaceId ?: "baru"}",
                isStudent = false,
                onBack = { navController.popBackStack() },
                onUseTouch = {},
            )
        }

        composable<OculaRoute.TeacherSpaceDetail> { entry ->
            val route = entry.safeRouteOrNull<OculaRoute.TeacherSpaceDetail>()
            if (route == null || route.spaceId.isBlank()) {
                InvalidRouteRedirect { navController.resetTo(OculaRoute.TeacherHome) }
                return@composable
            }
            OculaPlaceholderScreen(
                title = "Detail Ruang Belajar",
                detail = "spaceId=${route.spaceId}",
                isStudent = false,
                onBack = { navController.popBackStack() },
                onUseTouch = {},
            ) {
                Button(onClick = { navController.navigate(OculaRoute.TeacherSpaceEdit(route.spaceId)) }) {
                    Text("Edit Ruang")
                }
                Button(onClick = { navController.navigate(OculaRoute.TeacherJoinCode(route.spaceId)) }) {
                    Text("Kode Undangan")
                }
                Button(onClick = { navController.navigate(OculaRoute.TeacherStudents(route.spaceId)) }) {
                    Text("Daftar Siswa")
                }
                Button(onClick = { navController.navigate(OculaRoute.TeacherSubjects(route.spaceId)) }) {
                    Text("Mata Pelajaran & Topik")
                }
                Button(onClick = { navController.navigate(OculaRoute.TeacherProgress(route.spaceId)) }) {
                    Text("Progres Kelas")
                }
            }
        }

        composable<OculaRoute.TeacherJoinCode> { entry ->
            val route = entry.safeRouteOrNull<OculaRoute.TeacherJoinCode>()
            if (route == null || route.spaceId.isBlank()) {
                InvalidRouteRedirect { navController.resetTo(OculaRoute.TeacherHome) }
                return@composable
            }
            OculaPlaceholderScreen(
                title = "Kode Undangan",
                detail = "spaceId=${route.spaceId}",
                isStudent = false,
                onBack = { navController.popBackStack() },
                onUseTouch = {},
            )
        }

        composable<OculaRoute.TeacherStudents> { entry ->
            val route = entry.safeRouteOrNull<OculaRoute.TeacherStudents>()
            if (route == null || route.spaceId.isBlank()) {
                InvalidRouteRedirect { navController.resetTo(OculaRoute.TeacherHome) }
                return@composable
            }
            OculaPlaceholderScreen(
                title = "Siswa Terdaftar",
                detail = "spaceId=${route.spaceId}",
                isStudent = false,
                onBack = { navController.popBackStack() },
                onUseTouch = {},
            )
        }

        composable<OculaRoute.TeacherSubjects> { entry ->
            val route = entry.safeRouteOrNull<OculaRoute.TeacherSubjects>()
            if (route == null || route.spaceId.isBlank()) {
                InvalidRouteRedirect { navController.resetTo(OculaRoute.TeacherHome) }
                return@composable
            }
            OculaPlaceholderScreen(
                title = "Mata Pelajaran & Topik",
                detail = "spaceId=${route.spaceId}",
                isStudent = false,
                onBack = { navController.popBackStack() },
                onUseTouch = {},
            )
        }

        composable<OculaRoute.TeacherMaterialEditor> { entry ->
            val route = entry.safeRouteOrNull<OculaRoute.TeacherMaterialEditor>()
            if (route == null || route.topicId.isBlank()) {
                InvalidRouteRedirect { navController.resetTo(OculaRoute.TeacherHome) }
                return@composable
            }
            OculaPlaceholderScreen(
                title = "Editor Materi",
                detail = "topicId=${route.topicId}, materialId=${route.materialId ?: "baru"}",
                isStudent = false,
                onBack = { navController.popBackStack() },
                onUseTouch = {},
            )
        }

        composable<OculaRoute.TeacherQuizEditor> { entry ->
            val route = entry.safeRouteOrNull<OculaRoute.TeacherQuizEditor>()
            if (route == null || route.topicId.isBlank()) {
                InvalidRouteRedirect { navController.resetTo(OculaRoute.TeacherHome) }
                return@composable
            }
            OculaPlaceholderScreen(
                title = "Editor Kuis",
                detail = "topicId=${route.topicId}, quizId=${route.quizId ?: "baru"}",
                isStudent = false,
                onBack = { navController.popBackStack() },
                onUseTouch = {},
            )
        }

        composable<OculaRoute.TeacherProgress> { entry ->
            val route = entry.safeRouteOrNull<OculaRoute.TeacherProgress>()
            if (route == null || route.spaceId.isBlank()) {
                InvalidRouteRedirect { navController.resetTo(OculaRoute.TeacherHome) }
                return@composable
            }
            OculaPlaceholderScreen(
                title = "Ringkasan Progres",
                detail = "spaceId=${route.spaceId}",
                isStudent = false,
                onBack = { navController.popBackStack() },
                onUseTouch = {},
            )
        }

        composable<OculaRoute.TeacherStudentProgress> { entry ->
            val route = entry.safeRouteOrNull<OculaRoute.TeacherStudentProgress>()
            if (route == null || route.enrollmentId.isBlank()) {
                InvalidRouteRedirect { navController.resetTo(OculaRoute.TeacherHome) }
                return@composable
            }
            OculaPlaceholderScreen(
                title = "Detail Progres Siswa",
                detail = "enrollmentId=${route.enrollmentId}",
                isStudent = false,
                onBack = { navController.popBackStack() },
                onUseTouch = {},
            )
        }
    }
}

private fun NavGraphBuilder.studentGraph(
    navController: NavController,
    onLogout: () -> Unit,
    onUseTouch: () -> Unit,
) {
    navigation<OculaRoute.StudentGraph>(
        startDestination = OculaRoute.StudentHome,
    ) {
        composable<OculaRoute.StudentHome> {
            OculaPlaceholderScreen(
                title = "Beranda Siswa",
                detail = "StudentGraph · StudentHome",
                isStudent = true,
                onBack = null,
                onUseTouch = onUseTouch,
            ) {
                Button(onClick = { navController.navigate(OculaRoute.StudentJoin) }) {
                    Text("Gabung Ruang Belajar")
                }
                Button(onClick = { navController.navigate(OculaRoute.StudentHistory()) }) {
                    Text("Riwayat Belajar")
                }
                Button(onClick = { navController.navigate(OculaRoute.StudentProfile) }) {
                    Text("Profil & Pengaturan")
                }
                TextButton(onClick = onLogout) {
                    Text("Keluar")
                }
            }
        }

        composable<OculaRoute.StudentJoin> {
            OculaPlaceholderScreen(
                title = "Gabung Ruang Belajar",
                detail = "StudentGraph · StudentJoin",
                isStudent = true,
                onBack = { navController.popBackStack() },
                onUseTouch = onUseTouch,
            )
        }

        composable<OculaRoute.StudentSubjects> { entry ->
            val route = entry.safeRouteOrNull<OculaRoute.StudentSubjects>()
            if (route == null || route.spaceId.isBlank() || route.enrollmentId.isBlank()) {
                InvalidRouteRedirect { navController.resetTo(OculaRoute.StudentHome) }
                return@composable
            }
            OculaPlaceholderScreen(
                title = "Mata Pelajaran",
                detail = "spaceId=${route.spaceId}, enrollmentId=${route.enrollmentId}",
                isStudent = true,
                onBack = { navController.popBackStack() },
                onUseTouch = onUseTouch,
            )
        }

        composable<OculaRoute.StudentTopics> { entry ->
            val route = entry.safeRouteOrNull<OculaRoute.StudentTopics>()
            if (route == null || route.subjectId.isBlank() || route.enrollmentId.isBlank()) {
                InvalidRouteRedirect { navController.resetTo(OculaRoute.StudentHome) }
                return@composable
            }
            OculaPlaceholderScreen(
                title = "Topik",
                detail = "subjectId=${route.subjectId}, enrollmentId=${route.enrollmentId}",
                isStudent = true,
                onBack = { navController.popBackStack() },
                onUseTouch = onUseTouch,
            )
        }

        composable<OculaRoute.StudentTopicContent> { entry ->
            val route = entry.safeRouteOrNull<OculaRoute.StudentTopicContent>()
            if (route == null || route.topicId.isBlank() || route.enrollmentId.isBlank()) {
                InvalidRouteRedirect { navController.resetTo(OculaRoute.StudentHome) }
                return@composable
            }
            OculaPlaceholderScreen(
                title = "Materi & Kuis",
                detail = "topicId=${route.topicId}, enrollmentId=${route.enrollmentId}",
                isStudent = true,
                onBack = { navController.popBackStack() },
                onUseTouch = onUseTouch,
            )
        }

        composable<OculaRoute.MaterialReader> { entry ->
            val route = entry.safeRouteOrNull<OculaRoute.MaterialReader>()
            if (route == null || route.materialId.isBlank() || route.enrollmentId.isBlank()) {
                InvalidRouteRedirect { navController.resetTo(OculaRoute.StudentHome) }
                return@composable
            }
            OculaPlaceholderScreen(
                title = "Pembaca Materi",
                detail = "materialId=${route.materialId}, enrollmentId=${route.enrollmentId}",
                isStudent = true,
                onBack = { navController.popBackStack() },
                onUseTouch = onUseTouch,
            )
        }

        composable<OculaRoute.QuizSession> { entry ->
            val route = entry.safeRouteOrNull<OculaRoute.QuizSession>()
            if (route == null || route.quizId.isBlank() || route.enrollmentId.isBlank()) {
                InvalidRouteRedirect { navController.resetTo(OculaRoute.StudentHome) }
                return@composable
            }
            // Saat submit berhasil nanti, gunakan helper ini agar back tidak kembali ke soal kuis.
            val navigateToResult: (String) -> Unit = { attemptId ->
                navController.navigate(
                    OculaRoute.QuizResult(
                        attemptId = attemptId,
                        enrollmentId = route.enrollmentId,
                    ),
                ) {
                    popUpTo<OculaRoute.QuizSession> { inclusive = true }
                    launchSingleTop = true
                }
            }
            OculaPlaceholderScreen(
                title = "Sesi Kuis",
                detail = "quizId=${route.quizId}, enrollmentId=${route.enrollmentId}",
                isStudent = true,
                onBack = { navController.popBackStack() },
                onUseTouch = onUseTouch,
            ) {
                TextButton(onClick = { navigateToResult("preview-attempt") }) {
                    Text("Contoh Ke Hasil Kuis")
                }
            }
        }

        composable<OculaRoute.QuizResult> { entry ->
            val route = entry.safeRouteOrNull<OculaRoute.QuizResult>()
            if (route == null || route.attemptId.isBlank() || route.enrollmentId.isBlank()) {
                InvalidRouteRedirect { navController.resetTo(OculaRoute.StudentHome) }
                return@composable
            }
            OculaPlaceholderScreen(
                title = "Hasil Kuis",
                detail = "attemptId=${route.attemptId}, enrollmentId=${route.enrollmentId}",
                isStudent = true,
                onBack = { navController.popBackStack() },
                onUseTouch = onUseTouch,
            )
        }

        composable<OculaRoute.StudentHistory> { entry ->
            val route = entry.safeRouteOrNull<OculaRoute.StudentHistory>()
            if (route == null) {
                InvalidRouteRedirect { navController.resetTo(OculaRoute.StudentHome) }
                return@composable
            }
            OculaPlaceholderScreen(
                title = "Riwayat Belajar",
                detail = "enrollmentId=${route.enrollmentId ?: "semua"}",
                isStudent = true,
                onBack = { navController.popBackStack() },
                onUseTouch = onUseTouch,
            )
        }

        composable<OculaRoute.StudentProfile> {
            OculaPlaceholderScreen(
                title = "Profil Siswa",
                detail = "StudentGraph · StudentProfile",
                isStudent = true,
                onBack = { navController.popBackStack() },
                onUseTouch = onUseTouch,
            ) {
                Button(onClick = { navController.navigate(OculaRoute.AccessibilitySettings) }) {
                    Text("Pengaturan Aksesibilitas")
                }
                Button(onClick = { navController.navigate(OculaRoute.GazeCalibration) }) {
                    Text("Kalibrasi Tatapan")
                }
                TextButton(onClick = onLogout) {
                    Text("Keluar")
                }
            }
        }

        composable<OculaRoute.AccessibilitySettings> {
            OculaPlaceholderScreen(
                title = "Pengaturan Aksesibilitas",
                detail = "StudentGraph · AccessibilitySettings (route backend belum aktif)",
                isStudent = true,
                onBack = { navController.popBackStack() },
                onUseTouch = onUseTouch,
            )
        }

        composable<OculaRoute.GazeCalibration> {
            OculaPlaceholderScreen(
                title = "Kalibrasi Tatapan",
                detail = "StudentGraph · GazeCalibration (route backend belum aktif)",
                isStudent = true,
                onBack = { navController.popBackStack() },
                onUseTouch = onUseTouch,
            )
        }
    }
}

private inline fun <reified T : Any> NavBackStackEntry.safeRouteOrNull(): T? {
    return try {
        toRoute<T>()
    } catch (_: IllegalArgumentException) {
        null
    } catch (_: SerializationException) {
        null
    }
}

private fun NavController.resetTo(homeRoute: OculaRoute) {
    navigate(homeRoute) {
        popUpTo(graph.id) { inclusive = true }
        launchSingleTop = true
    }
}

@Composable
private fun InvalidRouteRedirect(onRedirect: () -> Unit) {
    LaunchedEffect(Unit) {
        onRedirect()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OculaPlaceholderScreen(
    title: String,
    detail: String,
    isStudent: Boolean,
    onBack: (() -> Unit)?,
    onUseTouch: () -> Unit,
    content: @Composable ColumnScope.() -> Unit = {},
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = title,
                        modifier = Modifier.semantics { heading() },
                    )
                },
                navigationIcon = {
                    if (onBack != null) {
                        TextButton(onClick = onBack) {
                            Text("Kembali")
                        }
                    }
                },
                actions = {
                    if (isStudent) {
                        TextButton(onClick = onUseTouch) {
                            Text("Mode sentuh")
                        }
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(text = detail)
            Spacer(modifier = Modifier.height(4.dp))
            content()
        }
    }
}