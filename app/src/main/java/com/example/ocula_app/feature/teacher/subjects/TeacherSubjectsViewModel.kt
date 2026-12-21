package com.example.ocula_app.feature.teacher.subjects

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ocula_app.core.common.AppResult
import com.example.ocula_app.domain.model.ContentStatus
import com.example.ocula_app.domain.model.Material
import com.example.ocula_app.domain.model.Quiz
import com.example.ocula_app.domain.model.Subject
import com.example.ocula_app.domain.model.Topic
import com.example.ocula_app.domain.repository.TeacherContentRepository
import com.example.ocula_app.domain.repository.TeacherQuizRepository
import com.example.ocula_app.feature.teacher.common.formatContentError
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TeacherSubjectsViewModel(
    val spaceId: String,
    private val contentRepository: TeacherContentRepository,
    private val quizRepository: TeacherQuizRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(TeacherSubjectsUiState())
    val uiState: StateFlow<TeacherSubjectsUiState> = _uiState.asStateFlow()

    private val _effects = Channel<TeacherSubjectsEffect>(Channel.BUFFERED)
    val effects: Flow<TeacherSubjectsEffect> = _effects.receiveAsFlow()

    init {
        loadSubjectsAndTopics()
    }

    fun loadSubjectsAndTopics() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val subjectsResult = contentRepository.getSubjects(spaceId)) {
                is AppResult.Success -> {
                    val subjects = subjectsResult.value
                    val topicsMap = mutableMapOf<String, List<Topic>>()
                    val materialsMap = mutableMapOf<String, List<Material>>()
                    val quizzesMap = mutableMapOf<String, List<Quiz>>()

                    var partialErrorMsg: String? = null

                    for (subject in subjects) {
                        when (val topicsResult = contentRepository.getTopics(subject.id)) {
                            is AppResult.Success -> {
                                val topics = topicsResult.value
                                topicsMap[subject.id] = topics

                                for (topic in topics) {
                                    when (val matResult = contentRepository.getMaterials(topic.id)) {
                                        is AppResult.Success -> materialsMap[topic.id] = matResult.value
                                        is AppResult.Failure -> materialsMap[topic.id] = emptyList()
                                    }
                                    when (val quizResult = quizRepository.getQuizzes(topic.id)) {
                                        is AppResult.Success -> quizzesMap[topic.id] = quizResult.value
                                        is AppResult.Failure -> quizzesMap[topic.id] = emptyList()
                                    }
                                }
                            }
                            is AppResult.Failure -> {
                                topicsMap[subject.id] = emptyList()
                                partialErrorMsg = formatContentError(topicsResult.error)
                            }
                        }
                    }

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            subjects = subjects,
                            topicsMap = topicsMap,
                            materialsMap = materialsMap,
                            quizzesMap = quizzesMap,
                            errorMessage = partialErrorMsg,
                        )
                    }
                }
                is AppResult.Failure -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = formatContentError(subjectsResult.error),
                        )
                    }
                }
            }
        }
    }

    fun openCreateSubjectDialog() {
        _uiState.update {
            it.copy(
                showCreateSubjectDialog = true,
                editingSubject = null,
                subjectTitleInput = "",
                subjectDescInput = "",
                subjectTitleError = null,
                errorMessage = null,
            )
        }
    }

    fun openEditSubjectDialog(subject: Subject) {
        _uiState.update {
            it.copy(
                showCreateSubjectDialog = true,
                editingSubject = subject,
                subjectTitleInput = subject.title,
                subjectDescInput = subject.description.orEmpty(),
                subjectTitleError = null,
                errorMessage = null,
            )
        }
    }

    fun closeSubjectDialog() {
        _uiState.update { it.copy(showCreateSubjectDialog = false, editingSubject = null) }
    }

    fun onSubjectTitleChanged(value: String) {
        val trimmed = value.trim()
        val err = when {
            trimmed.isBlank() -> "Judul tidak boleh kosong"
            trimmed.length > 160 -> "Judul maksimal 160 karakter"
            else -> null
        }
        _uiState.update {
            it.copy(
                subjectTitleInput = value,
                subjectTitleError = err,
                errorMessage = null,
            )
        }
    }

    fun onSubjectDescChanged(value: String) {
        _uiState.update { it.copy(subjectDescInput = value, errorMessage = null) }
    }

    fun submitSubject() {
        val currentState = _uiState.value
        if (currentState.isSavingSubject) return

        val title = currentState.subjectTitleInput.trim()
        if (title.isBlank() || title.length > 160) {
            _uiState.update { it.copy(subjectTitleError = "Judul wajib diisi (maks. 160 karakter)") }
            return
        }

        val editing = currentState.editingSubject

        viewModelScope.launch {
            _uiState.update { it.copy(isSavingSubject = true, errorMessage = null) }
            val result = if (editing == null) {
                contentRepository.createSubject(
                    spaceId = spaceId,
                    title = title,
                    description = currentState.subjectDescInput.ifBlank { null },
                )
            } else {
                contentRepository.updateSubject(
                    subjectId = editing.id,
                    title = title,
                    description = currentState.subjectDescInput.trim(),
                )
            }
            _uiState.update { it.copy(isSavingSubject = false) }

            when (result) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(showCreateSubjectDialog = false, editingSubject = null) }
                    _effects.send(TeacherSubjectsEffect.ShowMessage(if (editing == null) "Mata pelajaran berhasil dibuat" else "Mata pelajaran berhasil diubah"))
                    loadSubjectsAndTopics()
                }
                is AppResult.Failure -> {
                    _uiState.update { it.copy(errorMessage = formatContentError(result.error)) }
                }
            }
        }
    }

    fun toggleSubjectArchive(subject: Subject) {
        val newStatus = if (subject.status == ContentStatus.ACTIVE) ContentStatus.ARCHIVED else ContentStatus.ACTIVE
        viewModelScope.launch {
            _uiState.update { it.copy(isSavingSubject = true, errorMessage = null) }
            val result = contentRepository.updateSubject(subjectId = subject.id, status = newStatus)
            _uiState.update { it.copy(isSavingSubject = false) }
            when (result) {
                is AppResult.Success -> {
                    _effects.send(TeacherSubjectsEffect.ShowMessage("Status mata pelajaran diperbarui"))
                    loadSubjectsAndTopics()
                }
                is AppResult.Failure -> {
                    _uiState.update { it.copy(errorMessage = formatContentError(result.error)) }
                }
            }
        }
    }

    fun openCreateTopicDialog(subjectId: String) {
        _uiState.update {
            it.copy(
                showCreateTopicSubjectId = subjectId,
                editingTopic = null,
                topicTitleInput = "",
                topicDescInput = "",
                topicTitleError = null,
                errorMessage = null,
            )
        }
    }

    fun openEditTopicDialog(topic: Topic) {
        _uiState.update {
            it.copy(
                showCreateTopicSubjectId = topic.subjectId,
                editingTopic = topic,
                topicTitleInput = topic.title,
                topicDescInput = topic.description.orEmpty(),
                topicTitleError = null,
                errorMessage = null,
            )
        }
    }

    fun closeTopicDialog() {
        _uiState.update { it.copy(showCreateTopicSubjectId = null, editingTopic = null) }
    }

    fun onTopicTitleChanged(value: String) {
        val trimmed = value.trim()
        val err = when {
            trimmed.isBlank() -> "Judul tidak boleh kosong"
            trimmed.length > 160 -> "Judul maksimal 160 karakter"
            else -> null
        }
        _uiState.update {
            it.copy(
                topicTitleInput = value,
                topicTitleError = err,
                errorMessage = null,
            )
        }
    }

    fun onTopicDescChanged(value: String) {
        _uiState.update { it.copy(topicDescInput = value, errorMessage = null) }
    }

    fun submitTopic() {
        val currentState = _uiState.value
        if (currentState.isSavingTopic) return
        val targetSubjectId = currentState.showCreateTopicSubjectId ?: return

        val title = currentState.topicTitleInput.trim()
        if (title.isBlank() || title.length > 160) {
            _uiState.update { it.copy(topicTitleError = "Judul topik wajib diisi (maks. 160 karakter)") }
            return
        }

        val editing = currentState.editingTopic

        viewModelScope.launch {
            _uiState.update { it.copy(isSavingTopic = true, errorMessage = null) }
            val result = if (editing == null) {
                contentRepository.createTopic(
                    subjectId = targetSubjectId,
                    title = title,
                    description = currentState.topicDescInput.ifBlank { null },
                )
            } else {
                contentRepository.updateTopic(
                    topicId = editing.id,
                    title = title,
                    description = currentState.topicDescInput.trim(),
                )
            }
            _uiState.update { it.copy(isSavingTopic = false) }

            when (result) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(showCreateTopicSubjectId = null, editingTopic = null) }
                    _effects.send(TeacherSubjectsEffect.ShowMessage(if (editing == null) "Topik berhasil dibuat" else "Topik berhasil diubah"))
                    loadSubjectsAndTopics()
                }
                is AppResult.Failure -> {
                    _uiState.update { it.copy(errorMessage = formatContentError(result.error)) }
                }
            }
        }
    }

    fun toggleTopicArchive(topic: Topic) {
        val newStatus = if (topic.status == ContentStatus.ACTIVE) ContentStatus.ARCHIVED else ContentStatus.ACTIVE
        viewModelScope.launch {
            _uiState.update { it.copy(isSavingTopic = true, errorMessage = null) }
            val result = contentRepository.updateTopic(topicId = topic.id, status = newStatus)
            _uiState.update { it.copy(isSavingTopic = false) }
            when (result) {
                is AppResult.Success -> {
                    _effects.send(TeacherSubjectsEffect.ShowMessage("Status topik diperbarui"))
                    loadSubjectsAndTopics()
                }
                is AppResult.Failure -> {
                    _uiState.update { it.copy(errorMessage = formatContentError(result.error)) }
                }
            }
        }
    }

    fun onMaterialClick(topicId: String, materialId: String? = null) {
        viewModelScope.launch {
            _effects.send(TeacherSubjectsEffect.NavigateToMaterialEditor(topicId = topicId, materialId = materialId))
        }
    }

    fun onQuizClick(topicId: String, quizId: String? = null) {
        viewModelScope.launch {
            _effects.send(TeacherSubjectsEffect.NavigateToQuizEditor(topicId = topicId, quizId = quizId))
        }
    }

    fun onBackClick() {
        viewModelScope.launch {
            _effects.send(TeacherSubjectsEffect.NavigateBack)
        }
    }

    class Factory(
        private val spaceId: String,
        private val contentRepository: TeacherContentRepository,
        private val quizRepository: TeacherQuizRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TeacherSubjectsViewModel(spaceId, contentRepository, quizRepository) as T
        }
    }
}
