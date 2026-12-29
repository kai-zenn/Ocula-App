package com.example.ocula_app.core.navigation

import kotlinx.serialization.Serializable

/**
 * Definisi route type-safe untuk Navigation Compose.
 * Aturan: parameter route hanya boleh berisi ID (bukan nama, join code, PIN, atau token).
 */
@Serializable
sealed interface OculaRoute {

    // Graph containers
    @Serializable
    data object AuthGraph : OculaRoute

    @Serializable
    data object TeacherGraph : OculaRoute

    @Serializable
    data object StudentGraph : OculaRoute

    // AuthGraph
    @Serializable
    data object RoleSelection : OculaRoute

    @Serializable
    data object TeacherLogin : OculaRoute

    @Serializable
    data object TeacherRegister : OculaRoute

    @Serializable
    data object StudentLogin : OculaRoute

    @Serializable
    data object StudentRegister : OculaRoute

    @Serializable
    data object Unreachable : OculaRoute

    // TeacherGraph
    @Serializable
    data object TeacherHome : OculaRoute

    @Serializable
    data object TeacherSpaces : OculaRoute

    @Serializable
    data object TeacherProfile : OculaRoute

    @Serializable
    data class TeacherSpaceEdit(val spaceId: String? = null) : OculaRoute

    @Serializable
    data class TeacherSpaceDetail(val spaceId: String) : OculaRoute

    @Serializable
    data class TeacherJoinCode(val spaceId: String) : OculaRoute

    @Serializable
    data class TeacherStudents(val spaceId: String) : OculaRoute

    @Serializable
    data class TeacherSubjects(val spaceId: String) : OculaRoute

    @Serializable
    data class TeacherSubjectDetail(val spaceId: String, val subjectId: String) : OculaRoute

    @Serializable
    data class TeacherTopicDetail(
        val spaceId: String,
        val subjectId: String,
        val topicId: String,
    ) : OculaRoute

    @Serializable
    data class TeacherMaterialEditor(
        val topicId: String,
        val materialId: String? = null,
    ) : OculaRoute

    @Serializable
    data class TeacherQuizEditor(
        val topicId: String,
        val quizId: String? = null,
    ) : OculaRoute

    @Serializable
    data class TeacherProgress(val spaceId: String) : OculaRoute

    @Serializable
    data class TeacherStudentProgress(val enrollmentId: String) : OculaRoute

    // StudentGraph
    @Serializable
    data object StudentHome : OculaRoute

    @Serializable
    data object StudentJoin : OculaRoute

    @Serializable
    data class StudentSubjects(
        val spaceId: String,
        val enrollmentId: String,
    ) : OculaRoute

    @Serializable
    data class StudentTopics(
        val spaceId: String,
        val subjectId: String,
        val enrollmentId: String,
    ) : OculaRoute

    @Serializable
    data class StudentTopicContent(
        val topicId: String,
        val enrollmentId: String,
    ) : OculaRoute

    @Serializable
    data class StudentMaterial(
        val enrollmentId: String,
        val materialId: String,
    ) : OculaRoute

    @Serializable
    data class MaterialReader(
        val materialId: String,
        val enrollmentId: String,
        val attachmentId: String,
    ) : OculaRoute

    @Serializable
    data class QuizSession(
        val quizId: String,
        val enrollmentId: String,
    ) : OculaRoute

    @Serializable
    data class QuizResult(
        val attemptId: String,
        val enrollmentId: String,
    ) : OculaRoute

    @Serializable
    data class StudentQuiz(
        val enrollmentId: String,
        val quizId: String,
        val publishedVersionId: String = "",
    ) : OculaRoute

    @Serializable
    data class StudentQuizResult(
        val enrollmentId: String,
        val attemptId: String,
    ) : OculaRoute

    @Serializable
    data class StudentHistory(val enrollmentId: String? = null) : OculaRoute

    @Serializable
    data object StudentProfile : OculaRoute

    @Serializable
    data object AccessibilitySettings : OculaRoute

    @Serializable
    data class GazeCalibration(val recalibrate: Boolean = false) : OculaRoute
}

/**
 * Event navigasi sekali jalan (one-off) yang dipancarkan oleh ViewModel ke layer UI.
 * ViewModel tidak pernah memegang NavController secara langsung.
 */
sealed interface NavigationEvent {
    data class Navigate(val route: OculaRoute) : NavigationEvent
    data class ReplaceQuizWithResult(
        val attemptId: String,
        val enrollmentId: String,
    ) : NavigationEvent
    data object Back : NavigationEvent
}