package com.example.ocula_app.feature.student.subjects

import com.example.ocula_app.domain.model.Material
import com.example.ocula_app.domain.model.MaterialProgressStatus
import com.example.ocula_app.domain.model.StudentQuizSummary
import com.example.ocula_app.domain.model.Subject
import com.example.ocula_app.domain.model.Topic

data class StudentSubjectsUiState(
    val spaceId: String = "",
    val enrollmentId: String = "",
    val isLoadingSubjects: Boolean = false,
    val subjects: List<Subject> = emptyList(),
    val selectedSubjectId: String? = null,
    val isLoadingTopics: Boolean = false,
    val topics: List<Topic> = emptyList(),
    val selectedTopicId: String? = null,
    val isLoadingTopicContent: Boolean = false,
    val materials: List<Material> = emptyList(),
    val quizzes: List<StudentQuizSummary> = emptyList(),
    val materialStatusById: Map<String, MaterialProgressStatus> = emptyMap(),
    val errorMessage: String? = null,
    val topicErrorMessage: String? = null,
)

sealed interface StudentSubjectsEffect {
    data object NavigateBack : StudentSubjectsEffect
    data class NavigateToMaterial(
        val enrollmentId: String,
        val materialId: String,
    ) : StudentSubjectsEffect
    data class NavigateToQuiz(
        val enrollmentId: String,
        val quizId: String,
        val publishedVersionId: String,
    ) : StudentSubjectsEffect
}
