package com.example.ocula_app.feature.student.topics

/** Materi dalam satu topik. Status diambil dari progres belajar siswa. */
data class TopicMaterialRow(
    val materialId: String,
    val title: String,
    val isCompleted: Boolean,
    val isStarted: Boolean,
)

/** Kuis dalam satu topik. */
data class TopicQuizRow(
    val quizId: String,
    val publishedVersionId: String,
    val title: String,
    val isDone: Boolean,
    val scoreText: String?,
)

data class TopicSection(
    val topicId: String,
    val title: String,
    val materials: List<TopicMaterialRow>,
    val quizzes: List<TopicQuizRow>,
)

data class StudentTopicsUiState(
    val spaceId: String = "",
    val subjectId: String = "",
    val enrollmentId: String = "",
    val subjectTitle: String = "",
    val isLoading: Boolean = false,
    val sections: List<TopicSection> = emptyList(),
    val errorMessage: String? = null,
)

sealed interface StudentTopicsEffect {
    data object NavigateBack : StudentTopicsEffect

    data class NavigateToMaterial(
        val enrollmentId: String,
        val materialId: String,
    ) : StudentTopicsEffect

    data class NavigateToQuiz(
        val enrollmentId: String,
        val quizId: String,
        val publishedVersionId: String,
        val quizTitle: String,
    ) : StudentTopicsEffect
}
