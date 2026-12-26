package com.example.ocula_app.feature.teacher.spaces

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ocula_app.core.common.AppError
import com.example.ocula_app.domain.model.SpaceStatus
import com.example.ocula_app.ui.theme.Disabled
import com.example.ocula_app.ui.theme.Error
import com.example.ocula_app.ui.theme.Lexend
import com.example.ocula_app.ui.theme.Manrope
import com.example.ocula_app.ui.theme.OculaBody
import com.example.ocula_app.ui.theme.OculaCaption
import com.example.ocula_app.ui.theme.OculaLabel
import com.example.ocula_app.ui.theme.OculaRadius
import com.example.ocula_app.ui.theme.OculaTheme
import com.example.ocula_app.ui.theme.Outline
import com.example.ocula_app.ui.theme.Primary
import com.example.ocula_app.ui.theme.PrimaryPressed
import com.example.ocula_app.ui.theme.Surface as SurfaceColor
import com.example.ocula_app.ui.theme.TextPrimary
import com.example.ocula_app.ui.theme.TextSecondary

// Layar formulir ruang (Buat/Ubah ruang).
// Mode ditentukan oleh spaceId: null = buat, terisi = ubah.

private const val MaxNameLength = 150

private val ErrorPressed = Color(0xFFB91C1C)
private val ControlShape = RoundedCornerShape(14.dp)
private val ButtonShape = RoundedCornerShape(16.dp)

private val ButtonLabelStyle = TextStyle(
    fontFamily = Manrope,
    fontWeight = FontWeight.SemiBold,
    fontSize = 15.sp,
    lineHeight = 20.sp,
)

private val HeaderTitleStyle = TextStyle(
    fontFamily = Lexend,
    fontWeight = FontWeight.SemiBold,
    fontSize = 18.sp,
    lineHeight = 24.sp,
    color = Color.White,
)

private val DialogTitleStyle = TextStyle(
    fontFamily = Lexend,
    fontWeight = FontWeight.SemiBold,
    fontSize = 22.sp,
    lineHeight = 28.sp,
    color = TextPrimary,
)

@Composable
fun TeacherSpaceEditScreen(
    viewModel: TeacherSpaceEditViewModel,
    onNavigateBack: () -> Unit,
    onSaveSuccess: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val name by viewModel.name.collectAsStateWithLifecycle()
    val description by viewModel.description.collectAsStateWithLifecycle()
    val nameError by viewModel.nameError.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val isSaving by viewModel.isSaving.collectAsStateWithLifecycle()
    val saveError by viewModel.saveError.collectAsStateWithLifecycle()
    val saveSuccess by viewModel.saveSuccess.collectAsStateWithLifecycle()

    LaunchedEffect(saveSuccess) {
        if (saveSuccess) {
            onSaveSuccess()
        }
    }

    TeacherSpaceEditContent(
        isEditMode = !viewModel.spaceId.isNullOrBlank(),
        name = name,
        description = description,
        nameError = nameError,
        isLoading = isLoading,
        isSaving = isSaving,
        saveError = saveError,
        onNameChange = viewModel::onNameChanged,
        onDescriptionChange = viewModel::onDescriptionChanged,
        onSave = viewModel::save,
        onArchive = {
            viewModel.onStatusChanged(SpaceStatus.ARCHIVED)
            viewModel.save()
        },
        onNavigateBack = onNavigateBack,
        modifier = modifier,
    )
}

@Composable
private fun TeacherSpaceEditContent(
    isEditMode: Boolean,
    name: String,
    description: String,
    nameError: String?,
    isLoading: Boolean,
    isSaving: Boolean,
    saveError: AppError?,
    onNameChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onSave: () -> Unit,
    onArchive: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showArchiveDialog by remember { mutableStateOf(false) }
    var headerHeightPx by remember { mutableIntStateOf(0) }

    // Kartu putih menimpa 24dp bagian bawah header, seperti -mt-[24px] di HTML.
    val density = LocalDensity.current
    val sheetTop = with(density) { (headerHeightPx.toDp() - 24.dp).coerceAtLeast(0.dp) }

    val title = if (isEditMode) "Ubah ruang" else "Buat ruang"

    Box(modifier = modifier.fillMaxSize().background(PrimaryPressed)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .onSizeChanged { headerHeightPx = it.height },
        ) {
            SpaceEditHeader(title = title, onNavigateBack = onNavigateBack)
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = sheetTop)
                .clip(OculaRadius.Sheet)
                .background(SurfaceColor),
        ) {
            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = PrimaryPressed)
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .imePadding()
                        .navigationBarsPadding()
                        .padding(start = 20.dp, top = 32.dp, end = 20.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(24.dp),
                ) {
                    // Nama ruang (wajib, maks 150 karakter)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(text = "Nama ruang", style = OculaLabel)
                            Text(text = "${name.length}/$MaxNameLength", style = OculaCaption)
                        }
                        OutlinedTextField(
                            value = name,
                            onValueChange = { if (it.length <= MaxNameLength) onNameChange(it) },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = {
                                Text(text = "Masukkan nama ruang", style = OculaBody.copy(color = Disabled))
                            },
                            singleLine = true,
                            textStyle = OculaBody,
                            shape = ControlShape,
                            isError = nameError != null,
                            colors = spaceFieldColors(),
                        )
                        if (nameError != null) {
                            Text(text = nameError, style = OculaCaption.copy(color = Error))
                        }
                    }

                    // Deskripsi (opsional)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(text = "Deskripsi", style = OculaLabel)
                            Text(text = "Opsional", style = OculaCaption)
                        }
                        OutlinedTextField(
                            value = description,
                            onValueChange = onDescriptionChange,
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = {
                                Text(
                                    text = "Tambahkan keterangan singkat tentang ruang ini",
                                    style = OculaBody.copy(color = Disabled),
                                )
                            },
                            minLines = 2,
                            maxLines = 4,
                            textStyle = OculaBody,
                            shape = ControlShape,
                            colors = spaceFieldColors(),
                        )
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    if (saveError != null) {
                        Text(
                            text = formatErrorMessage(saveError),
                            style = OculaCaption.copy(color = Error),
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(
                            onClick = onSave,
                            enabled = !isSaving && nameError == null && name.isNotBlank(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp),
                            shape = ButtonShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PrimaryPressed,
                                contentColor = Color.White,
                                disabledContainerColor = Outline,
                                disabledContentColor = TextSecondary,
                            ),
                        ) {
                            if (isSaving) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp,
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                            }
                            Text(text = "Simpan", style = ButtonLabelStyle)
                        }

                        if (isEditMode) {
                            OutlinedButton(
                                onClick = { showArchiveDialog = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp),
                                shape = ButtonShape,
                                border = BorderStroke(1.5.dp, Error),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorPressed),
                            ) {
                                Text(text = "Arsipkan ruang", style = ButtonLabelStyle)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showArchiveDialog) {
        AlertDialog(
            onDismissRequest = { showArchiveDialog = false },
            shape = OculaRadius.Dialog,
            containerColor = SurfaceColor,
            title = { Text(text = "Arsipkan ruang ini?", style = DialogTitleStyle) },
            text = {
                Text(
                    text = "Ruang yang diarsipkan tidak bisa menerima kode gabung baru.",
                    style = OculaBody.copy(color = TextSecondary),
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showArchiveDialog = false
                        onArchive()
                    },
                    shape = ButtonShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Error,
                        contentColor = Color.White,
                    ),
                ) {
                    Text(text = "Arsipkan", style = ButtonLabelStyle)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showArchiveDialog = false },
                    shape = ButtonShape,
                    border = BorderStroke(1.5.dp, Outline),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
                ) {
                    Text(text = "Batal", style = ButtonLabelStyle)
                }
            },
        )
    }
}

@Composable
private fun SpaceEditHeader(
    title: String,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 8.dp, top = 4.dp, end = 20.dp, bottom = 36.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onNavigateBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Kembali",
                tint = Color.White,
            )
        }
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = title,
            style = HeaderTitleStyle,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .semantics { heading() },
        )
    }
}

@Composable
private fun spaceFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    focusedContainerColor = SurfaceColor,
    unfocusedContainerColor = SurfaceColor,
    focusedBorderColor = Primary,
    unfocusedBorderColor = Outline,
    errorBorderColor = Error,
    cursorColor = Primary,
)

private fun formatErrorMessage(error: AppError): String {
    return when (error) {
        AppError.Network -> "Gagal terhubung ke jaringan."
        AppError.Timeout -> "Koneksi waktu habis."
        is AppError.Api -> error.message
        AppError.Unexpected -> "Terjadi kesalahan tidak terduga."
    }
}

@Preview(name = "Buat ruang", showBackground = true)
@Composable
private fun TeacherSpaceCreatePreview() {
    OculaTheme {
        TeacherSpaceEditContent(
            isEditMode = false,
            name = "",
            description = "",
            nameError = null,
            isLoading = false,
            isSaving = false,
            saveError = null,
            onNameChange = {},
            onDescriptionChange = {},
            onSave = {},
            onArchive = {},
            onNavigateBack = {},
        )
    }
}

@Preview(name = "Ubah ruang", showBackground = true)
@Composable
private fun TeacherSpaceEditPreview() {
    OculaTheme {
        TeacherSpaceEditContent(
            isEditMode = true,
            name = "Ruang A",
            description = "Kelas Matematika dan IPA semester genap.",
            nameError = null,
            isLoading = false,
            isSaving = false,
            saveError = null,
            onNameChange = {},
            onDescriptionChange = {},
            onSave = {},
            onArchive = {},
            onNavigateBack = {},
        )
    }
}
