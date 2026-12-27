package com.example.ocula_app.feature.teacher.spaces

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ocula_app.R
import com.example.ocula_app.core.common.AppError
import com.example.ocula_app.core.common.UiState
import com.example.ocula_app.domain.model.LearningSpace
import com.example.ocula_app.domain.model.SpaceStatus
import com.example.ocula_app.ui.components.OculaTextureSheetScreen
import com.example.ocula_app.ui.components.TeacherBottomBar
import com.example.ocula_app.ui.components.TeacherTab
import com.example.ocula_app.ui.theme.Disabled
import com.example.ocula_app.ui.theme.Error
import com.example.ocula_app.ui.theme.Manrope
import com.example.ocula_app.ui.theme.OculaBody
import com.example.ocula_app.ui.theme.OculaCaption
import com.example.ocula_app.ui.theme.OculaLabel
import com.example.ocula_app.ui.theme.OculaRadius
import com.example.ocula_app.ui.theme.OculaStudentDisplay
import com.example.ocula_app.ui.theme.OculaStudentSection
import com.example.ocula_app.ui.theme.OculaTheme
import com.example.ocula_app.ui.theme.OculaTitle
import com.example.ocula_app.ui.theme.Outline
import com.example.ocula_app.ui.theme.Primary
import com.example.ocula_app.ui.theme.PrimaryPressed
import com.example.ocula_app.ui.theme.Surface as SurfaceColor
import com.example.ocula_app.ui.theme.TextPrimary
import com.example.ocula_app.ui.theme.TextSecondary

// Layar daftar ruang belajar dari sisi guru

private const val MaxNameLength = 150

private val ButtonShape = RoundedCornerShape(16.dp)
private val ControlShape = RoundedCornerShape(14.dp)
private val CardShape = RoundedCornerShape(16.dp)

private val ButtonLabelStyle = TextStyle(
    fontFamily = Manrope,
    fontWeight = FontWeight.SemiBold,
    fontSize = 15.sp,
    lineHeight = 20.sp,
)

@Composable
fun TeacherSpacesScreen(
    viewModel: TeacherSpacesViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToDetail: (String) -> Unit,
    onNavigateToEdit: (String?) -> Unit,
    onNavigateToProfile: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    // onNavigateBack dan onNavigateToEdit tidak dipakai langsung (tab utama, pembuatan lewat sheet).
    // Parameter tetap ada supaya OculaNavHost tidak perlu diubah.
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val studentCounts by viewModel.studentCounts.collectAsStateWithLifecycle()
    val isCreating by viewModel.isCreating.collectAsStateWithLifecycle()
    val createError by viewModel.createError.collectAsStateWithLifecycle()

    TeacherSpacesContent(
        uiState = uiState,
        studentCounts = studentCounts,
        isCreating = isCreating,
        createError = createError,
        onNavigateToDetail = onNavigateToDetail,
        onReload = viewModel::loadSpaces,
        onCreateSpace = viewModel::createSpace,
        onNavigateToProfile = onNavigateToProfile,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TeacherSpacesContent(
    uiState: UiState<List<LearningSpace>>,
    studentCounts: Map<String, Int>,
    isCreating: Boolean,
    createError: AppError?,
    onNavigateToDetail: (String) -> Unit,
    onReload: () -> Unit,
    onCreateSpace: (String, () -> Unit) -> Unit,
    onNavigateToProfile: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var showCreateSheet by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        bottomBar = {
            TeacherBottomBar(
                selected = TeacherTab.RUANG,
                onRuangClick = {},
                onProfilClick = onNavigateToProfile,
            )
        },
        floatingActionButton = {
            if (uiState is UiState.Content) {
                ExtendedFloatingActionButton(
                    onClick = { showCreateSheet = true },
                    icon = { Icon(imageVector = Icons.Rounded.Add, contentDescription = null) },
                    text = { Text(text = "Ruang baru", style = ButtonLabelStyle) },
                    containerColor = PrimaryPressed,
                    contentColor = Color.White,
                    shape = ButtonShape,
                )
            }
        },
    ) { innerPadding ->
        OculaTextureSheetScreen(
            title = "Ruang belajar",
            modifier = Modifier.padding(innerPadding),
            headerHeight = 200.dp,
            headerBottomPadding = 24.dp,
            headerTopContent = {
                Image(
                    painter = painterResource(R.drawable.logo_ocula_lockup_white),
                    contentDescription = "Ocula",
                    modifier = Modifier.height(48.dp),
                )
            },
            titleStyle = OculaStudentDisplay,
        ) {
            when (val state = uiState) {
                is UiState.Loading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(240.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(color = PrimaryPressed)
                    }
                }
                is UiState.Empty -> {
                    EmptySpaces(onCreate = { showCreateSheet = true })
                }
                is UiState.Error -> {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = formatErrorMessage(state.error),
                            style = OculaBody.copy(color = Error),
                            textAlign = TextAlign.Center,
                        )
                        OutlinedButton(onClick = onReload, shape = ButtonShape) {
                            Text(text = "Coba lagi", style = ButtonLabelStyle)
                        }
                    }
                }
                is UiState.Content -> {
                    state.value.forEach { space ->
                        SpaceRow(
                            name = space.name,
                            studentCount = studentCounts[space.id],
                            onClick = { onNavigateToDetail(space.id) },
                        )
                    }
                    // Ruang di bawah FAB tetap bisa di-scroll.
                    Spacer(modifier = Modifier.height(72.dp))
                }
            }
        }
    }

    if (showCreateSheet) {
        CreateSpaceSheet(
            isCreating = isCreating,
            createError = createError,
            onDismiss = { showCreateSheet = false },
            onCreate = { name -> onCreateSpace(name) { showCreateSheet = false } },
        )
    }
}

@Composable
private fun SpaceRow(
    name: String,
    studentCount: Int?,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 80.dp)
            .clip(CardShape)
            .background(SurfaceColor)
            .border(1.dp, Outline, CardShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = name,
                style = OculaStudentSection,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = if (studentCount == null) "Memuat..." else "$studentCount pelajar",
                style = OculaBody.copy(color = TextSecondary),
            )
        }
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = TextSecondary,
        )
    }
}

@Composable
private fun EmptySpaces(onCreate: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Image(
            painter = painterResource(R.drawable.empty_t1_ruang_belajar),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp),
        )
        Text(
            text = "Belum ada ruang belajar",
            style = OculaStudentSection,
            textAlign = TextAlign.Center,
        )
        Text(
            text = "Buat ruang pertama untuk mulai mengundang pelajar.",
            style = OculaBody.copy(color = TextSecondary),
            textAlign = TextAlign.Center,
        )
        Button(
            onClick = onCreate,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp),
            shape = ButtonShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = PrimaryPressed,
                contentColor = Color.White,
            ),
        ) {
            Text(text = "Ruang baru", style = ButtonLabelStyle)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreateSpaceSheet(
    isCreating: Boolean,
    createError: AppError?,
    onDismiss: () -> Unit,
    onCreate: (String) -> Unit,
) {
    var name by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = SurfaceColor,
        shape = OculaRadius.Sheet,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(text = "Ruang baru", style = OculaTitle)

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
                    onValueChange = { if (it.length <= MaxNameLength) name = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text(text = "Masukkan nama ruang", style = OculaBody.copy(color = Disabled))
                    },
                    singleLine = true,
                    textStyle = OculaBody,
                    shape = ControlShape,
                    colors = sheetFieldColors(),
                )
            }

            if (createError != null) {
                Text(
                    text = formatErrorMessage(createError),
                    style = OculaCaption.copy(color = Error),
                )
            }

            Button(
                onClick = { onCreate(name) },
                enabled = name.isNotBlank() && !isCreating,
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
                if (isCreating) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = Color.White,
                        strokeWidth = 2.dp,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(text = "Buat ruang", style = ButtonLabelStyle)
            }
        }
    }
}

@Composable
private fun sheetFieldColors() = OutlinedTextFieldDefaults.colors(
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

@Preview(name = "T1 Ruang belajar (terisi)", showBackground = true)
@Composable
private fun TeacherSpacesPopulatedPreview() {
    OculaTheme {
        TeacherSpacesContent(
            uiState = UiState.Content(
                listOf(
                    LearningSpace("s1", "t1", "Ruang A", null, SpaceStatus.ACTIVE, "", ""),
                    LearningSpace("s2", "t1", "Ruang B", null, SpaceStatus.ACTIVE, "", ""),
                    LearningSpace("s3", "t1", "Ruang C", null, SpaceStatus.ACTIVE, "", ""),
                ),
            ),
            studentCounts = mapOf("s1" to 24, "s2" to 18, "s3" to 30),
            isCreating = false,
            createError = null,
            onNavigateToDetail = {},
            onReload = {},
            onCreateSpace = { _, _ -> },
        )
    }
}

@Preview(name = "Ruang belajar (kosong)", showBackground = true)
@Composable
private fun TeacherSpacesEmptyPreview() {
    OculaTheme {
        TeacherSpacesContent(
            uiState = UiState.Empty,
            studentCounts = emptyMap(),
            isCreating = false,
            createError = null,
            onNavigateToDetail = {},
            onReload = {},
            onCreateSpace = { _, _ -> },
        )
    }
}
