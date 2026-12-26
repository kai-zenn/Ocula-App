package com.example.ocula_app.feature.student.subjects

import com.example.ocula_app.domain.model.Subject

/** Tab utama di layar detail ruang belajar. */
enum class StudentRoomTab(val label: String) {
    MATERI("Materi"),
    KUIS("Kuis"),
    PENGUMUMAN("Pengumuman"),
}

/** Satu baris kuis di tab Kuis, sudah digabung dari seluruh mapel dan topik dalam ruang. */
data class StudentRoomQuizItem(
    val quizId: String,
    val publishedVersionId: String,
    val title: String,
    val subjectTitle: String,
    val topicTitle: String,
    val isDone: Boolean,
    val scoreText: String?,
)

data class StudentSubjectsUiState(
    val spaceId: String = "",
    val enrollmentId: String = "",
    val spaceName: String = "",
    val isLoading: Boolean = false,
    val subjects: List<Subject> = emptyList(),
    val selectedTab: StudentRoomTab = StudentRoomTab.MATERI,
    val isLoadingQuizzes: Boolean = false,
    val quizItems: List<StudentRoomQuizItem> = emptyList(),
    val quizzesError: String? = null,
    val errorMessage: String? = null,
)

sealed interface StudentSubjectsEffect {
    data object NavigateBack : StudentSubjectsEffect

    data class NavigateToTopics(
        val spaceId: String,
        val subjectId: String,
        val enrollmentId: String,
    ) : StudentSubjectsEffect

    data class NavigateToQuiz(
        val enrollmentId: String,
        val quizId: String,
        val publishedVersionId: String,
    ) : StudentSubjectsEffect
}
