package com.example.ocula_app.feature.teacher.materials

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle

private val ATTACHMENT_MIME_TYPES = arrayOf(
    "application/pdf",
    "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
    "application/vnd.openxmlformats-officedocument.presentationml.presentation",
)

@Composable
fun TeacherMaterialEditorRoute(
    viewModel: TeacherMaterialEditorViewModel,
    onNavigateBack: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val documentPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.uploadAttachment(context, uri)
        }
    }

    LaunchedEffect(viewModel.effects) {
        viewModel.effects.collect { effect ->
            when (effect) {
                TeacherMaterialEditorEffect.NavigateBack -> onNavigateBack()
                is TeacherMaterialEditorEffect.ShowMessage -> {
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                }
                TeacherMaterialEditorEffect.LaunchDocumentPicker -> {
                    documentPickerLauncher.launch(ATTACHMENT_MIME_TYPES)
                }
            }
        }
    }

    TeacherMaterialEditorScreen(
        state = uiState,
        onBackClick = { viewModel.onBackClick() },
        onTitleChanged = { viewModel.onTitleChanged(it) },
        onDescChanged = { viewModel.onDescChanged(it) },
        onContentTextChanged = { viewModel.onContentTextChanged(it) },
        onSaveClick = { viewModel.saveMaterial() },
        onPublishClick = { viewModel.publishMaterial() },
        onArchiveClick = { viewModel.archiveMaterial() },
        onRetryClick = {
            viewModel.materialId?.let { id -> viewModel.loadMaterial(id) }
        },
        onAddAttachmentClick = { viewModel.onShowPermissionConsent() },
        onDismissPermissionConsent = { viewModel.onDismissPermissionConsent() },
        onConsentGranted = { viewModel.onConsentGranted() },
        onConfirmDeleteAttachment = { attachment -> viewModel.confirmDeleteAttachment(attachment) },
        onDismissDeleteConsent = { viewModel.onDismissDeleteConsent() },
        onDeleteAttachment = { attachmentId -> viewModel.deleteAttachment(attachmentId) },
        onDownloadAttachment = { attachment -> viewModel.downloadAndOpenAttachment(context, attachment) },
    )
}
