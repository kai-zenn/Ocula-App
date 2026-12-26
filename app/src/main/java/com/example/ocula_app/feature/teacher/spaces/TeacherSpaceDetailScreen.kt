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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ocula_app.R
import com.example.ocula_app.core.common.AppError
import com.example.ocula_app.core.common.UiState
import com.example.ocula_app.domain.model.ContentStatus
import com.example.ocula_app.domain.model.LearningSpace
import com.example.ocula_app.domain.model.SpaceStatus
import com.example.ocula_app.domain.model.Subject
import com.example.ocula_app.ui.components.OculaHeaderBackButton
import com.example.ocula_app.ui.theme.Error
import com.example.ocula_app.ui.theme.Lexend
import com.example.ocula_app.ui.theme.Manrope
import com.example.ocula_app.ui.theme.OculaBody
import com.example.ocula_app.ui.theme.OculaCaption
import com.example.ocula_app.ui.theme.OculaRadius
import com.example.ocula_app.ui.theme.OculaStudentSection
import com.example.ocula_app.ui.theme.OculaTheme
import com.example.ocula_app.ui.theme.Outline
import com.example.ocula_app.ui.theme.Primary
import com.example.ocula_app.ui.theme.PrimaryPressed
import com.example.ocula_app.ui.theme.PrimarySoft
import com.example.ocula_app.ui.theme.Surface as SurfaceColor
import com.example.ocula_app.ui.theme.TextPrimary
import com.example.ocula_app.ui.theme.TextSecondary

// Layar detail ruang.

private val CardShape = RoundedCornerShape(16.dp)
private val ButtonShape = RoundedCornerShape(16.dp)

private val SectionStyle = TextStyle(
    fontFamily = Lexend,
    fontWeight = FontWeight.SemiBold,
    fontSize = 18.sp,
    lineHeight = 24.sp,
    color = TextPrimary,
)

private val HeaderTitleStyle = TextStyle(
    fontFamily = Lexend,
    fontWeight = FontWeight.SemiBold,
    fontSize = 18.sp,
    lineHeight = 24.sp,
    color = Color.White,
)

private val ButtonLabelStyle = TextStyle(
    fontFamily = Manrope,
    fontWeight = FontWeight.SemiBold,
    fontSize = 15.sp,
    lineHeight = 20.sp,
)

@Composable
fun TeacherSpaceDetailScreen(
    viewModel: TeacherSpaceDetailViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToEdit: (String) -> Unit,
    onNavigateToJoinCode: (String) -> Unit,
    onNavigateToStudents: (String) -> Unit,
    onNavigateToSubjects: (String) -> Unit,
    onNavigateToSubjectDetail: (String) -> Unit,
    onNavigateToProgress: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    // onNavigateToProgress tidak ditampilkan karena belum diperlukan. Parameter dipertahankan agar nav host tidak berubah.
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val subjects by viewModel.subjects.collectAsStateWithLifecycle()

    TeacherSpaceDetailContent(
        uiState = uiState,
        subjects = subjects,
        onNavigateBack = onNavigateBack,
        onNavigateToEdit = onNavigateToEdit,
        onNavigateToJoinCode = onNavigateToJoinCode,
        onNavigateToStudents = onNavigateToStudents,
        onNavigateToSubjects = onNavigateToSubjects,
        onNavigateToSubjectDetail = onNavigateToSubjectDetail,
        onRetry = viewModel::loadSpace,
        modifier = modifier,
    )
}

@Composable
private fun TeacherSpaceDetailContent(
    uiState: UiState<LearningSpace>,
    subjects: List<SubjectSummary>,
    onNavigateBack: () -> Unit,
    onNavigateToEdit: (String) -> Unit,
    onNavigateToJoinCode: (String) -> Unit,
    onNavigateToStudents: (String) -> Unit,
    onNavigateToSubjects: (String) -> Unit,
    onNavigateToSubjectDetail: (String) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val space = (uiState as? UiState.Content)?.value
    var headerHeightPx by remember { mutableIntStateOf(0) }
    val density = LocalDensity.current
    // Kartu putih menimpa 24dp bagian bawah header, seperti -mt-[24px] di HTML.
    val sheetTop = with(density) { (headerHeightPx.toDp() - 24.dp).coerceAtLeast(0.dp) }

    Box(modifier = modifier.fillMaxSize().background(PrimaryPressed)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .onSizeChanged { headerHeightPx = it.height },
        ) {
            DetailHeader(
                title = space?.name ?: "Ruang belajar",
                showEdit = space != null,
                onBack = onNavigateBack,
                onEdit = { space?.let { onNavigateToEdit(it.id) } },
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = sheetTop)
                .clip(OculaRadius.Sheet)
                .background(SurfaceColor),
        ) {
            when (val state = uiState) {
                is UiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = PrimaryPressed)
                    }
                }
                is UiState.Empty -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(text = "Ruang belajar tidak ditemukan.", style = OculaBody)
                    }
                }
                is UiState.Error -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = formatErrorMessage(state.error),
                                style = OculaBody.copy(color = Error),
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            androidx.compose.material3.OutlinedButton(
                                onClick = onRetry,
                                shape = ButtonShape,
                            ) {
                                Text(text = "Coba lagi", style = ButtonLabelStyle)
                            }
                        }
                    }
                }
                is UiState.Content -> {
                    DetailBody(
                        space = state.value,
                        subjects = subjects,
                        onNavigateToJoinCode = onNavigateToJoinCode,
                        onNavigateToStudents = onNavigateToStudents,
                        onNavigateToSubjects = onNavigateToSubjects,
                        onNavigateToSubjectDetail = onNavigateToSubjectDetail,
                    )
                }
            }
        }

        if (space != null) {
            ExtendedFloatingActionButton(
                onClick = { onNavigateToSubjects(space.id) },
                icon = { Icon(imageVector = Icons.Rounded.Add, contentDescription = null) },
                text = { Text(text = "Mata belajar", style = ButtonLabelStyle) },
                containerColor = PrimaryPressed,
                contentColor = Color.White,
                shape = ButtonShape,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .padding(end = 20.dp, bottom = 24.dp),
            )
        }
    }
}

@Composable
private fun DetailHeader(
    title: String,
    showEdit: Boolean,
    onBack: () -> Unit,
    onEdit: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 8.dp, top = 4.dp, end = 8.dp, bottom = 36.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OculaHeaderBackButton(onClick = onBack)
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
        if (showEdit) {
            IconButton(onClick = onEdit) {
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = "Ubah ruang",
                    tint = Color.White,
                )
            }
        }
    }
}

@Composable
private fun DetailBody(
    space: LearningSpace,
    subjects: List<SubjectSummary>,
    onNavigateToJoinCode: (String) -> Unit,
    onNavigateToStudents: (String) -> Unit,
    onNavigateToSubjects: (String) -> Unit,
    onNavigateToSubjectDetail: (String) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 20.dp, top = 24.dp, end = 20.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AccessCard(
                label = "Kode gabung",
                onClick = { onNavigateToJoinCode(space.id) },
                modifier = Modifier.weight(1f),
            )
            AccessCard(
                label = "Daftar pelajar",
                onClick = { onNavigateToStudents(space.id) },
                modifier = Modifier.weight(1f),
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(text = "Mata belajar", style = SectionStyle)
            if (subjects.isEmpty()) {
                Text(
                    text = "Belum ada mata pelajaran.",
                    style = OculaBody.copy(color = TextSecondary),
                )
            } else {
                subjects.forEach { summary ->
                    SubjectCard(
                        summary = summary,
                        onClick = { onNavigateToSubjectDetail(summary.subject.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun AccessCard(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .heightIn(min = 80.dp)
            .clip(CardShape)
            .background(SurfaceColor)
            .border(1.dp, Outline, CardShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = SectionStyle,
            modifier = Modifier.weight(1f),
        )
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = TextSecondary,
        )
    }
}

@Composable
private fun SubjectCard(
    summary: SubjectSummary,
    onClick: () -> Unit,
) {
    val (artColor, artRes) = subjectArt(summary.subject)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(SurfaceColor)
            .border(1.dp, Outline, CardShape)
            .clickable(onClick = onClick),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(96.dp)
                .background(artColor),
            contentAlignment = Alignment.CenterEnd,
        ) {
            if (artRes != null) {
                Image(
                    painter = painterResource(artRes),
                    contentDescription = null,
                    modifier = Modifier
                        .padding(end = 16.dp)
                        .size(112.dp),
                )
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = summary.subject.title,
                    style = OculaStudentSection,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${summary.topicCount} topik",
                    style = OculaCaption,
                )
            }
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = TextSecondary,
            )
        }
    }
}

// Warna latar dan ilustrasi mengikuti HTML T3. Mapel di luar daftar HTML memakai latar default.
private fun subjectArt(subject: Subject): Pair<Color, Int?> {
    val title = subject.title.lowercase()
    return when {
        "matematika" in title -> PrimarySoft to R.drawable.ill_mapel_matematika
        "indonesia" in title -> Color(0xFFE3ECFD) to R.drawable.ill_mapel_bahasa_indonesia
        "inggris" in title -> Color(0xFFEEE9FC) to R.drawable.ill_mapel_bahasa_inggris_baru
        "ipa" in title -> Color(0xFFFBF0DC) to R.drawable.ill_mapel_ipa
        "ips" in title -> Color(0xFFF9E3EA) to R.drawable.ill_mapel_ips
        "pjok" in title -> Color(0xFFE6F6EC) to R.drawable.ill_mapel_pjok
        "seni" in title -> Color(0xFFFDECEC) to R.drawable.ill_mapel_seni_budaya
        else -> PrimarySoft to null
    }
}

private fun formatErrorMessage(error: AppError): String {
    return when (error) {
        AppError.Network -> "Gagal terhubung ke jaringan."
        AppError.Timeout -> "Koneksi waktu habis."
        is AppError.Api -> error.message
        AppError.Unexpected -> "Terjadi kesalahan tidak terduga."
    }
}

@Preview(name = "T3 Detail ruang", showBackground = true)
@Composable
private fun TeacherSpaceDetailPreview() {
    OculaTheme {
        TeacherSpaceDetailContent(
            uiState = UiState.Content(
                LearningSpace("s1", "t1", "Ruang A", "Kelas Matematika dan IPA semester genap.", SpaceStatus.ACTIVE, "", ""),
            ),
            subjects = listOf(
                SubjectSummary(Subject("m1", "s1", "Matematika", null, 0, ContentStatus.ACTIVE, "", ""), 4),
                SubjectSummary(Subject("b1", "s1", "Bahasa Indonesia", null, 1, ContentStatus.ACTIVE, "", ""), 3),
                SubjectSummary(Subject("e1", "s1", "Bahasa Inggris", null, 2, ContentStatus.ACTIVE, "", ""), 2),
                SubjectSummary(Subject("i1", "s1", "IPA", null, 3, ContentStatus.ACTIVE, "", ""), 5),
            ),
            onNavigateBack = {},
            onNavigateToEdit = {},
            onNavigateToJoinCode = {},
            onNavigateToStudents = {},
            onNavigateToSubjects = {},
            onNavigateToSubjectDetail = {},
            onRetry = {},
        )
    }
}
