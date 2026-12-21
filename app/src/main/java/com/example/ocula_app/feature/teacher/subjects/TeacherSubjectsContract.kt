package com.example.ocula_app.feature.teacher.subjects

import com.example.ocula_app.domain.model.Material
import com.example.ocula_app.domain.model.Quiz
import com.example.ocula_app.domain.model.Subject
import com.example.ocula_app.domain.model.Topic

data class TeacherSubjectsUiState(
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isSavingSubject: Boolean = false,
    val isSavingTopic: Boolean = false,
    val subjects: List<Subject> = emptyList(),
    val topicsMap: Map<String, List<Topic>> = emptyMap(),
    val materialsMap: Map<String, List<Material>> = emptyMap(),
    val quizzesMap: Map<String, List<Quiz>> = emptyMap(),
    val subjectTitleInput: String = "",
    val subjectDescInput: String = "",
    val subjectTitleError: String? = null,
    val topicTitleInput: String = "",
    val topicDescInput: String = "",
    val topicTitleError: String? = null,
    val showCreateSubjectDialog: Boolean = false,
    val showCreateTopicSubjectId: String? = null,
    val editingSubject: Subject? = null,
    val editingTopic: Topic? = null,
    val errorMessage: String? = null,
)

sealed interface TeacherSubjectsEffect {
    data object NavigateBack : TeacherSubjectsEffect
    data class NavigateToMaterialEditor(val topicId: String, val materialId: String? = null) : TeacherSubjectsEffect
    data class NavigateToQuizEditor(val topicId: String, val quizId: String? = null) : TeacherSubjectsEffect
    data class ShowMessage(val message: String) : TeacherSubjectsEffect
}
