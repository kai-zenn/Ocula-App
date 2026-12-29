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
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ocula_app.OculaApplication
import com.example.ocula_app.feature.auth.RoleSelectionScreen
import com.example.ocula_app.feature.auth.StudentLoginScreen
import com.example.ocula_app.feature.auth.StudentLoginViewModel
import com.example.ocula_app.feature.auth.StudentRegisterScreen
import com.example.ocula_app.feature.auth.StudentRegisterViewModel
import com.example.ocula_app.feature.auth.TeacherLoginScreen
import com.example.ocula_app.feature.auth.TeacherLoginViewModel
import com.example.ocula_app.feature.auth.TeacherRegisterScreen
import com.example.ocula_app.feature.auth.TeacherRegisterViewModel
import com.example.ocula_app.feature.auth.UnreachableScreen
import com.example.ocula_app.feature.teacher.joincode.TeacherJoinCodeScreen
import com.example.ocula_app.feature.teacher.joincode.TeacherJoinCodeViewModel
import com.example.ocula_app.feature.teacher.materials.TeacherMaterialEditorRoute
import com.example.ocula_app.feature.teacher.materials.TeacherMaterialEditorViewModel
import com.example.ocula_app.feature.teacher.quizzes.TeacherQuizEditorRoute
import com.example.ocula_app.feature.teacher.quizzes.TeacherQuizEditorViewModel
import com.example.ocula_app.feature.teacher.spaces.TeacherSpaceDetailScreen
import com.example.ocula_app.feature.teacher.spaces.TeacherSpaceDetailViewModel
import com.example.ocula_app.feature.teacher.spaces.TeacherSpaceEditScreen
import com.example.ocula_app.feature.teacher.spaces.TeacherSpaceEditViewModel
import com.example.ocula_app.feature.teacher.spaces.TeacherSpacesScreen
import com.example.ocula_app.feature.teacher.spaces.TeacherSpacesViewModel
import com.example.ocula_app.feature.teacher.students.TeacherStudentsScreen
import com.example.ocula_app.feature.teacher.students.TeacherStudentsViewModel
import com.example.ocula_app.feature.teacher.subjects.TeacherSubjectsRoute
import com.example.ocula_app.feature.teacher.subjects.TeacherSubjectsViewModel
import com.example.ocula_app.feature.teacher.subjects.TeacherSubjectDetailScreen
import com.example.ocula_app.feature.teacher.subjects.TeacherSubjectDetailViewModel
import com.example.ocula_app.feature.teacher.profile.TeacherProfileScreen
import com.example.ocula_app.feature.teacher.topics.TeacherTopicDetailScreen
import com.example.ocula_app.feature.teacher.topics.TeacherTopicDetailViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ocula_app.feature.student.home.StudentHomeRoute
import com.example.ocula_app.feature.student.home.StudentHomeViewModel
import com.example.ocula_app.feature.student.learning.StudentMaterialRoute
import com.example.ocula_app.feature.student.learning.StudentMaterialViewModel
import com.example.ocula_app.feature.student.learning.MaterialReaderRoute
import com.example.ocula_app.core.gaze.source.GazeSource
import com.example.ocula_app.core.gaze.ui.GazeInputHost
import com.example.ocula_app.core.gaze.ui.GazeInteractionHost
import com.example.ocula_app.feature.student.quizz.StudentQuizRoute
import com.example.ocula_app.feature.student.quizz.StudentQuizViewModel
import com.example.ocula_app.feature.student.result.StudentQuizResultRoute
import com.example.ocula_app.feature.student.result.StudentQuizResultViewModel
import com.example.ocula_app.feature.student.subjects.StudentSubjectsRoute
import com.example.ocula_app.feature.student.subjects.StudentSubjectsViewModel
import com.example.ocula_app.feature.student.topics.StudentTopicsRoute
import com.example.ocula_app.feature.student.topics.StudentTopicsViewModel
import com.example.ocula_app.feature.student.profile.StudentProfileScreen
import com.example.ocula_app.feature.student.calibration.GazeCalibrationRoute
import com.example.ocula_app.feature.student.calibration.GazeCalibrationViewModel
import com.example.ocula_app.feature.student.calibration.GazeCalibrationViewModelFactory
import com.example.ocula_app.core.gaze.source.GazeConfig
import com.example.ocula_app.core.gaze.source.GazeSourceType
import com.example.ocula_app.domain.model.GazeCalibrationRecord
import com.example.ocula_app.domain.model.SessionState
import com.example.ocula_app.domain.model.SignOutReason
import com.example.ocula_app.domain.model.isCalibratedFor
import androidx.compose.runtime.remember
import kotlinx.coroutines.flow.map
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

            val context = LocalContext.current
            val gazeSource = (context.applicationContext as OculaApplication).container.gazeSource
            GazeAwareContent(
                enabled = destination == GateDestination.STUDENT,
                source = gazeSource,
            ) {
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
                                teacherName = (sessionState as? SessionState.SignedIn)?.user?.displayName.orEmpty(),
                                teacherEmail = (sessionState as? SessionState.SignedIn)?.user?.email.orEmpty(),
                            )
                        }

                        GateDestination.STUDENT -> {
                            studentGraph(
                                navController = navController,
                                onLogout = onLogout,
                                onUseTouch = onUseTouch,
                                displayName = (sessionState as? SessionState.SignedIn)?.user?.displayName ?: "",
                                ownerId = (sessionState as? SessionState.SignedIn)?.user?.id?.value ?: "",
                            )
                        }

                        GateDestination.RESTORING -> Unit
                    }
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
        RoleSelectionScreen(
            signOutReason = signOutReason,
            onNavigateToTeacherLogin = { navController.navigate(OculaRoute.TeacherLogin) },
            onNavigateToTeacherRegister = { navController.navigate(OculaRoute.TeacherRegister) },
            onNavigateToStudentLogin = { navController.navigate(OculaRoute.StudentLogin) },
            onNavigateToStudentRegister = { navController.navigate(OculaRoute.StudentRegister) },
        )
    }

    composable<OculaRoute.TeacherLogin> {
        val context = LocalContext.current
        val authRepository = (context.applicationContext as OculaApplication).container.authRepository
        val viewModel: TeacherLoginViewModel = viewModel(factory = TeacherLoginViewModel.Factory(authRepository))
        TeacherLoginScreen(
            viewModel = viewModel,
            onNavigateBack = { navController.popBackStack() },
            onNavigateToRegister = {
                navController.navigate(OculaRoute.TeacherRegister) {
                    popUpTo<OculaRoute.TeacherLogin> { inclusive = true }
                }
            },
        )
    }

    composable<OculaRoute.TeacherRegister> {
        val context = LocalContext.current
        val authRepository = (context.applicationContext as OculaApplication).container.authRepository
        val viewModel: TeacherRegisterViewModel = viewModel(factory = TeacherRegisterViewModel.Factory(authRepository))
        TeacherRegisterScreen(
            viewModel = viewModel,
            onNavigateBack = { navController.popBackStack() },
            onNavigateToLogin = {
                navController.navigate(OculaRoute.TeacherLogin) {
                    popUpTo<OculaRoute.TeacherRegister> { inclusive = true }
                }
            },
        )
    }

    composable<OculaRoute.StudentLogin> {
        val context = LocalContext.current
        val authRepository = (context.applicationContext as OculaApplication).container.authRepository
        val viewModel: StudentLoginViewModel = viewModel(factory = StudentLoginViewModel.Factory(authRepository))
        StudentLoginScreen(
            viewModel = viewModel,
            onNavigateBack = { navController.popBackStack() },
            onNavigateToRegister = {
                navController.navigate(OculaRoute.StudentRegister) {
                    popUpTo<OculaRoute.StudentLogin> { inclusive = true }
                }
            },
            onUseTouch = {},
        )
    }

    composable<OculaRoute.StudentRegister> {
        val context = LocalContext.current
        val authRepository = (context.applicationContext as OculaApplication).container.authRepository
        val viewModel: StudentRegisterViewModel = viewModel(factory = StudentRegisterViewModel.Factory(authRepository))
        StudentRegisterScreen(
            viewModel = viewModel,
            onNavigateBack = { navController.popBackStack() },
            onNavigateToLogin = {
                navController.navigate(OculaRoute.StudentLogin) {
                    popUpTo<OculaRoute.StudentRegister> { inclusive = true }
                }
            },
            onUseTouch = {},
        )
    }

    composable<OculaRoute.Unreachable> {
        UnreachableScreen(
            onRestoreRetry = onRestoreRetry,
            onNavigateToRoleSelection = {
                navController.navigate(OculaRoute.RoleSelection) {
                    popUpTo<OculaRoute.Unreachable> { inclusive = true }
                    launchSingleTop = true
                }
            },
        )
    }
}



private fun NavGraphBuilder.teacherGraph(
    navController: NavController,
    onLogout: () -> Unit,
    teacherName: String,
    teacherEmail: String,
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
            val context = LocalContext.current
            val repository = (context.applicationContext as OculaApplication).container.teacherSpaceRepository
            val viewModel: TeacherSpacesViewModel = viewModel(factory = TeacherSpacesViewModel.Factory(repository))
            TeacherSpacesScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToDetail = { spaceId -> navController.navigate(OculaRoute.TeacherSpaceDetail(spaceId)) },
                onNavigateToEdit = { spaceId -> navController.navigate(OculaRoute.TeacherSpaceEdit(spaceId)) },
                onNavigateToProfile = { navController.navigate(OculaRoute.TeacherProfile) { launchSingleTop = true } },
            )
        }

        composable<OculaRoute.TeacherProfile> {
            TeacherProfileScreen(
                displayName = teacherName,
                email = teacherEmail,
                onNavigateToRuang = { navController.navigate(OculaRoute.TeacherSpaces) { launchSingleTop = true } },
                onLogout = onLogout,
            )
        }

        composable<OculaRoute.TeacherSpaceEdit> { entry ->
            val route = entry.safeRouteOrNull<OculaRoute.TeacherSpaceEdit>()
            if (route == null) {
                InvalidRouteRedirect { navController.resetTo(OculaRoute.TeacherHome) }
                return@composable
            }
            val context = LocalContext.current
            val repository = (context.applicationContext as OculaApplication).container.teacherSpaceRepository
            val viewModel: TeacherSpaceEditViewModel = viewModel(
                key = route.spaceId ?: "new",
                factory = TeacherSpaceEditViewModel.Factory(route.spaceId, repository),
            )
            TeacherSpaceEditScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
                onSaveSuccess = { navController.popBackStack() },
            )
        }

        composable<OculaRoute.TeacherSpaceDetail> { entry ->
            val route = entry.safeRouteOrNull<OculaRoute.TeacherSpaceDetail>()
            if (route == null || route.spaceId.isBlank()) {
                InvalidRouteRedirect { navController.resetTo(OculaRoute.TeacherHome) }
                return@composable
            }
            val context = LocalContext.current
            val repository = (context.applicationContext as OculaApplication).container.teacherSpaceRepository
            val contentRepository = (context.applicationContext as OculaApplication).container.teacherContentRepository
            val viewModel: TeacherSpaceDetailViewModel = viewModel(
                key = route.spaceId,
                factory = TeacherSpaceDetailViewModel.Factory(route.spaceId, repository, contentRepository),
            )
            TeacherSpaceDetailScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToEdit = { spaceId -> navController.navigate(OculaRoute.TeacherSpaceEdit(spaceId)) },
                onNavigateToJoinCode = { spaceId -> navController.navigate(OculaRoute.TeacherJoinCode(spaceId)) },
                onNavigateToStudents = { spaceId -> navController.navigate(OculaRoute.TeacherStudents(spaceId)) },
                onNavigateToSubjects = { spaceId -> navController.navigate(OculaRoute.TeacherSubjects(spaceId)) },
                onNavigateToSubjectDetail = { subjectId -> navController.navigate(OculaRoute.TeacherSubjectDetail(route.spaceId, subjectId)) },
                onNavigateToProgress = { spaceId -> navController.navigate(OculaRoute.TeacherProgress(spaceId)) },
            )
        }

        composable<OculaRoute.TeacherJoinCode> { entry ->
            val route = entry.safeRouteOrNull<OculaRoute.TeacherJoinCode>()
            if (route == null || route.spaceId.isBlank()) {
                InvalidRouteRedirect { navController.resetTo(OculaRoute.TeacherHome) }
                return@composable
            }
            val context = LocalContext.current
            val repository = (context.applicationContext as OculaApplication).container.teacherSpaceRepository
            val viewModel: TeacherJoinCodeViewModel = viewModel(
                key = route.spaceId,
                factory = TeacherJoinCodeViewModel.Factory(route.spaceId, repository),
            )
            TeacherJoinCodeScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
            )
        }

        composable<OculaRoute.TeacherStudents> { entry ->
            val route = entry.safeRouteOrNull<OculaRoute.TeacherStudents>()
            if (route == null || route.spaceId.isBlank()) {
                InvalidRouteRedirect { navController.resetTo(OculaRoute.TeacherHome) }
                return@composable
            }
            val context = LocalContext.current
            val repository = (context.applicationContext as OculaApplication).container.teacherSpaceRepository
            val viewModel: TeacherStudentsViewModel = viewModel(
                key = route.spaceId,
                factory = TeacherStudentsViewModel.Factory(route.spaceId, repository),
            )
            TeacherStudentsScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
            )
        }

        composable<OculaRoute.TeacherSubjectDetail> { entry ->
            val route = entry.safeRouteOrNull<OculaRoute.TeacherSubjectDetail>()
            if (route == null || route.spaceId.isBlank() || route.subjectId.isBlank()) {
                InvalidRouteRedirect { navController.resetTo(OculaRoute.TeacherHome) }
                return@composable
            }
            val container = (LocalContext.current.applicationContext as OculaApplication).container
            val viewModel: TeacherSubjectDetailViewModel = viewModel(
                key = route.subjectId,
                factory = TeacherSubjectDetailViewModel.Factory(
                    route.spaceId,
                    route.subjectId,
                    container.teacherContentRepository,
                ),
            )
            TeacherSubjectDetailScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToTopic = { topicId ->
                    navController.navigate(OculaRoute.TeacherTopicDetail(route.spaceId, route.subjectId, topicId))
                },
            )
        }

        composable<OculaRoute.TeacherTopicDetail> { entry ->
            val route = entry.safeRouteOrNull<OculaRoute.TeacherTopicDetail>()
            if (route == null || route.topicId.isBlank()) {
                InvalidRouteRedirect { navController.resetTo(OculaRoute.TeacherHome) }
                return@composable
            }
            val container = (LocalContext.current.applicationContext as OculaApplication).container
            val viewModel: TeacherTopicDetailViewModel = viewModel(
                key = route.topicId,
                factory = TeacherTopicDetailViewModel.Factory(
                    route.spaceId,
                    route.subjectId,
                    route.topicId,
                    container.teacherContentRepository,
                    container.teacherQuizRepository,
                ),
            )
            TeacherTopicDetailScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
                onOpenMaterial = { materialId ->
                    navController.navigate(OculaRoute.TeacherMaterialEditor(route.topicId, materialId))
                },
                onOpenQuiz = { quizId ->
                    navController.navigate(OculaRoute.TeacherQuizEditor(route.topicId, quizId))
                },
            )
        }

        composable<OculaRoute.TeacherSubjects> { entry ->
            val route = entry.safeRouteOrNull<OculaRoute.TeacherSubjects>()
            if (route == null || route.spaceId.isBlank()) {
                InvalidRouteRedirect { navController.resetTo(OculaRoute.TeacherHome) }
                return@composable
            }
            val context = LocalContext.current
            val repository = (context.applicationContext as OculaApplication).container.teacherContentRepository
            val container = (context.applicationContext as OculaApplication).container
            val viewModel: TeacherSubjectsViewModel = viewModel(
                key = route.spaceId,
                factory = TeacherSubjectsViewModel.Factory(
                    route.spaceId,
                    container.teacherContentRepository,
                    container.teacherQuizRepository,
                ),
            )
            TeacherSubjectsRoute(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToMaterialEditor = { topicId, materialId ->
                    navController.navigate(OculaRoute.TeacherMaterialEditor(topicId, materialId))
                },
                onNavigateToQuizEditor = { topicId, quizId ->
                    navController.navigate(OculaRoute.TeacherQuizEditor(topicId, quizId))
                },
            )
        }

        composable<OculaRoute.TeacherMaterialEditor> { entry ->
            val route = entry.safeRouteOrNull<OculaRoute.TeacherMaterialEditor>()
            if (route == null || route.topicId.isBlank()) {
                InvalidRouteRedirect { navController.resetTo(OculaRoute.TeacherHome) }
                return@composable
            }
            val context = LocalContext.current
            val container = (context.applicationContext as OculaApplication).container
            val viewModel: TeacherMaterialEditorViewModel = viewModel(
                key = "${route.topicId}_${route.materialId ?: "new"}",
                factory = TeacherMaterialEditorViewModel.Factory(
                    topicId = route.topicId,
                    materialId = route.materialId,
                    repository = container.teacherContentRepository,
                    attachmentRepository = container.materialAttachmentRepository,
                ),
            )
            TeacherMaterialEditorRoute(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
            )
        }

        composable<OculaRoute.TeacherQuizEditor> { entry ->
            val route = entry.safeRouteOrNull<OculaRoute.TeacherQuizEditor>()
            if (route == null || route.topicId.isBlank()) {
                InvalidRouteRedirect { navController.resetTo(OculaRoute.TeacherHome) }
                return@composable
            }
            val context = LocalContext.current
            val repository = (context.applicationContext as OculaApplication).container.teacherQuizRepository
            val viewModel: TeacherQuizEditorViewModel = viewModel(
                key = "${route.topicId}_${route.quizId ?: "new"}",
                factory = TeacherQuizEditorViewModel.Factory(route.topicId, route.quizId, repository),
            )
            TeacherQuizEditorRoute(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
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
    displayName: String,
    ownerId: String,
) {
    navigation<OculaRoute.StudentGraph>(
        startDestination = OculaRoute.StudentHome,
    ) {
        composable<OculaRoute.StudentHome> {
            val context = LocalContext.current
            val container = (context.applicationContext as OculaApplication).container
            val repository = container.studentSpaceRepository
            val viewModel: StudentHomeViewModel = viewModel(factory = StudentHomeViewModel.Factory(repository))

            // Gerbang kalibrasi: hanya untuk sumber Eyedid, dan dilewati jika sudah dilewati di sesi ini.
            LaunchedEffect(Unit) {
                if (GazeConfig.sourceType != GazeSourceType.EYEDID) return@LaunchedEffect
                val calibrationRepository = container.gazeCalibrationRepository
                if (calibrationRepository.isPromptDismissedForSession()) return@LaunchedEffect
                val record = calibrationRepository.read()
                if (!record.isCalibratedFor(ownerId)) {
                    navController.navigate(OculaRoute.GazeCalibration(recalibrate = false)) {
                        popUpTo<OculaRoute.StudentHome> { inclusive = true }
                    }
                }
            }

            StudentHomeRoute(
                viewModel = viewModel,
                onNavigateToSubjects = { spaceId, enrollmentId ->
                    navController.navigate(OculaRoute.StudentSubjects(spaceId, enrollmentId))
                },
                onNavigateToProfile = {
                    navController.navigate(OculaRoute.StudentProfile) {
                        popUpTo<OculaRoute.StudentHome> { inclusive = false }
                        launchSingleTop = true
                    }
                },
            )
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
            val context = LocalContext.current
            val container = (context.applicationContext as OculaApplication).container
            val viewModel: StudentSubjectsViewModel = viewModel(
                key = "${route.spaceId}_${route.enrollmentId}",
                factory = StudentSubjectsViewModel.Factory(
                    spaceId = route.spaceId,
                    enrollmentId = route.enrollmentId,
                    studentSpaceRepository = container.studentSpaceRepository,
                    studentContentRepository = container.studentContentRepository,
                    studentQuizRepository = container.studentQuizRepository,
                ),
            )
            val refreshProgress by entry.savedStateHandle.getStateFlow("refresh_progress", false).collectAsStateWithLifecycle()
            LaunchedEffect(refreshProgress) {
                if (refreshProgress) {
                    viewModel.onRefresh()
                    entry.savedStateHandle["refresh_progress"] = false
                }
            }
            StudentSubjectsRoute(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToTopics = { spaceId, subjectId, enrollmentId ->
                    navController.navigate(OculaRoute.StudentTopics(spaceId, subjectId, enrollmentId))
                },
                onNavigateToQuiz = { enrollmentId, quizId, publishedVersionId ->
                    navController.navigate(
                        OculaRoute.StudentQuiz(
                            enrollmentId = enrollmentId,
                            quizId = quizId,
                            publishedVersionId = publishedVersionId,
                        ),
                    )
                },
            )
        }

        composable<OculaRoute.StudentTopics> { entry ->
            val route = entry.safeRouteOrNull<OculaRoute.StudentTopics>()
            if (route == null || route.spaceId.isBlank() || route.subjectId.isBlank() || route.enrollmentId.isBlank()) {
                InvalidRouteRedirect { navController.resetTo(OculaRoute.StudentHome) }
                return@composable
            }
            val context = LocalContext.current
            val container = (context.applicationContext as OculaApplication).container
            val viewModel: StudentTopicsViewModel = viewModel(
                key = "${route.spaceId}_${route.subjectId}_${route.enrollmentId}",
                factory = StudentTopicsViewModel.Factory(
                    spaceId = route.spaceId,
                    subjectId = route.subjectId,
                    enrollmentId = route.enrollmentId,
                    studentContentRepository = container.studentContentRepository,
                    studentQuizRepository = container.studentQuizRepository,
                    studentProgressRepository = container.studentProgressRepository,
                ),
            )
            val refreshTopics by entry.savedStateHandle.getStateFlow("refresh_progress", false).collectAsStateWithLifecycle()
            LaunchedEffect(refreshTopics) {
                if (refreshTopics) {
                    viewModel.onRefresh()
                    entry.savedStateHandle["refresh_progress"] = false
                }
            }
            StudentTopicsRoute(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToMaterial = { enrollmentId, materialId ->
                    navController.navigate(OculaRoute.StudentMaterial(enrollmentId = enrollmentId, materialId = materialId))
                },
                onNavigateToQuiz = { enrollmentId, quizId, publishedVersionId, quizTitle ->
                    navController.currentBackStackEntry?.savedStateHandle?.set("quiz_title", quizTitle)
                    navController.navigate(
                        OculaRoute.StudentQuiz(
                            enrollmentId = enrollmentId,
                            quizId = quizId,
                            publishedVersionId = publishedVersionId,
                        ),
                    )
                },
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

        composable<OculaRoute.StudentMaterial> { entry ->
            val route = entry.safeRouteOrNull<OculaRoute.StudentMaterial>()
            if (route == null || route.materialId.isBlank() || route.enrollmentId.isBlank()) {
                InvalidRouteRedirect { navController.resetTo(OculaRoute.StudentHome) }
                return@composable
            }
            val context = LocalContext.current
            val container = (context.applicationContext as OculaApplication).container
            val viewModel: StudentMaterialViewModel = viewModel(
                key = "${route.enrollmentId}_${route.materialId}",
                factory = StudentMaterialViewModel.Factory(
                    enrollmentId = route.enrollmentId,
                    materialId = route.materialId,
                    studentContentRepository = container.studentContentRepository,
                    studentProgressRepository = container.studentProgressRepository,
                    attachmentRepository = container.materialAttachmentRepository,
                ),
            )
            StudentMaterialRoute(
                viewModel = viewModel,
                onNavigateBack = { progressChanged ->
                    if (progressChanged) {
                        navController.previousBackStackEntry?.savedStateHandle?.set("refresh_progress", true)
                    }
                    navController.popBackStack()
                },
                onNavigateToReader = { attachmentId ->
                    navController.navigate(
                        OculaRoute.MaterialReader(
                            materialId = route.materialId,
                            enrollmentId = route.enrollmentId,
                            attachmentId = attachmentId,
                        ),
                    )
                },
            )
        }

        composable<OculaRoute.MaterialReader> { entry ->
            val route = entry.safeRouteOrNull<OculaRoute.MaterialReader>()
            if (route == null || route.materialId.isBlank() || route.enrollmentId.isBlank() || route.attachmentId.isBlank()) {
                InvalidRouteRedirect { navController.resetTo(OculaRoute.StudentHome) }
                return@composable
            }
            val context = LocalContext.current
            val repository = (context.applicationContext as OculaApplication).container.materialAttachmentRepository
            MaterialReaderRoute(
                materialId = route.materialId,
                enrollmentId = route.enrollmentId,
                attachmentId = route.attachmentId,
                repository = repository,
                onNavigateBack = { navController.popBackStack() },
            )
        }

        composable<OculaRoute.StudentQuiz> { entry ->
            val route = entry.safeRouteOrNull<OculaRoute.StudentQuiz>()
            if (route == null || route.quizId.isBlank() || route.enrollmentId.isBlank()) {
                InvalidRouteRedirect { navController.resetTo(OculaRoute.StudentHome) }
                return@composable
            }
            val context = LocalContext.current
            val container = (context.applicationContext as OculaApplication).container
            val viewModel: StudentQuizViewModel = viewModel(
                key = "${route.enrollmentId}_${route.quizId}_${route.publishedVersionId}",
                factory = StudentQuizViewModel.Factory(
                    enrollmentId = route.enrollmentId,
                    quizId = route.quizId,
                    publishedVersionId = route.publishedVersionId,
                    studentQuizRepository = container.studentQuizRepository,
                ),
            )
            StudentQuizRoute(
                viewModel = viewModel,
                onNavigateBack = {
                    navController.previousBackStackEntry?.savedStateHandle?.set("refresh_progress", true)
                    navController.popBackStack()
                },
                onNavigateToResult = { enrollmentId, attemptId ->
                    navController.navigate(
                        OculaRoute.StudentQuizResult(
                            enrollmentId = enrollmentId,
                            attemptId = attemptId,
                        ),
                    ) {
                        popUpTo<OculaRoute.StudentQuiz> { inclusive = true }
                        launchSingleTop = true
                    }
                },
            )
        }

        composable<OculaRoute.StudentQuizResult> { entry ->
            val route = entry.safeRouteOrNull<OculaRoute.StudentQuizResult>()
            if (route == null || route.attemptId.isBlank() || route.enrollmentId.isBlank()) {
                InvalidRouteRedirect { navController.resetTo(OculaRoute.StudentHome) }
                return@composable
            }
            val context = LocalContext.current
            val container = (context.applicationContext as OculaApplication).container
            val viewModel: StudentQuizResultViewModel = viewModel(
                key = "${route.enrollmentId}_${route.attemptId}",
                factory = StudentQuizResultViewModel.Factory(
                    enrollmentId = route.enrollmentId,
                    attemptId = route.attemptId,
                    studentQuizRepository = container.studentQuizRepository,
                ),
            )
            StudentQuizResultRoute(
                viewModel = viewModel,
                onNavigateToSubjects = {
                    navController.previousBackStackEntry?.savedStateHandle?.set("refresh_progress", true)
                    navController.popBackStack()
                },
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
            val container = (LocalContext.current.applicationContext as OculaApplication).container
            val isCalibrated by remember(container, ownerId) {
                container.gazeCalibrationRepository.observe()
                    .map<GazeCalibrationRecord?, Boolean?> { record -> record.isCalibratedFor(ownerId) }
            }.collectAsStateWithLifecycle(initialValue = null)

            StudentProfileScreen(
                displayName = displayName,
                isCalibrated = isCalibrated,
                onNavigateToRuang = {
                    navController.navigate(OculaRoute.StudentHome) {
                        popUpTo<OculaRoute.StudentHome> { inclusive = false }
                        launchSingleTop = true
                    }
                },
                onNavigateToCalibration = { recalibrate ->
                    navController.navigate(OculaRoute.GazeCalibration(recalibrate = recalibrate))
                },
                onLogout = onLogout,
            )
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

        composable<OculaRoute.GazeCalibration> { entry ->
            val route = entry.safeRouteOrNull<OculaRoute.GazeCalibration>()
            if (route == null) {
                InvalidRouteRedirect { navController.resetTo(OculaRoute.StudentHome) }
                return@composable
            }
            val container = (LocalContext.current.applicationContext as OculaApplication).container
            val viewModel: GazeCalibrationViewModel = viewModel(
                key = "gaze_calibration_${route.recalibrate}",
                factory = GazeCalibrationViewModelFactory(
                    calibrator = container.gazeCalibrator,
                    repository = container.gazeCalibrationRepository,
                    ownerId = ownerId,
                    recalibrate = route.recalibrate,
                ),
            )
            GazeCalibrationRoute(
                viewModel = viewModel,
                recalibrate = route.recalibrate,
                onExit = { navController.leaveCalibration() },
                onNavigateHome = { navController.resetTo(OculaRoute.StudentHome) },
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

/**
 * Keluar dari kalibrasi. Kembali ke profil jika datang dari profil; jika datang dari gerbang beranda
 * (beranda sudah dilepas dari back stack), kembali ke beranda.
 */
private fun NavController.leaveCalibration() {
    val cameFromProfile = previousBackStackEntry?.safeRouteOrNull<OculaRoute.StudentProfile>() != null
    if (cameFromProfile) {
        popBackStack()
    } else {
        resetTo(OculaRoute.StudentHome)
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

@Composable
private fun GazeAwareContent(
    enabled: Boolean,
    source: GazeSource,
    content: @Composable () -> Unit,
) {
    GazeInputHost(source = source, enabled = enabled) {
        if (enabled) {
            GazeInteractionHost(source = source, content = content)
        } else {
            content()
        }
    }
}

