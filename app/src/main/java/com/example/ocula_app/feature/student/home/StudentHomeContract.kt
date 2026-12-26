package com.example.ocula_app.feature.student.home

import com.example.ocula_app.domain.model.StudentEnrollment
import com.example.ocula_app.domain.model.StudentLearningSpace

data class StudentSpaceItem(
    val space: StudentLearningSpace,
    val enrollment: StudentEnrollment,
) {
    val spaceId: String get() = space.id
    val spaceName: String get() = space.name
    val spaceDescription: String? get() = space.description
    val enrollmentId: String get() = enrollment.id
}

data class StudentHomeUiState(
    val isLoading: Boolean = false,
    val spacesWithEnrollment: List<StudentSpaceItem> = emptyList(),
    val joinCodeInput: String = "",
    val isJoining: Boolean = false,
    val joinError: String? = null,
    val leavingEnrollmentId: String? = null,
    val errorMessage: String? = null,
)

sealed interface StudentHomeEffect {
    data class NavigateToSubjects(
        val spaceId: String,
        val enrollmentId: String,
    ) : StudentHomeEffect

    data class ShowMessage(val message: String) : StudentHomeEffect

    data object JoinSucceeded : StudentHomeEffect
}
