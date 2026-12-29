package com.example.ocula_app.feature.student.room

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ocula_app.R
import com.example.ocula_app.ui.theme.Manrope
import com.example.ocula_app.core.gaze.ui.gazeTarget

// Warna bersama, gaya teks, dan komponen tata letak untuk layar ruang belajar siswa.

internal val RoomPrimary = Color(0xFF0E8A7F)
internal val RoomPrimaryPressed = Color(0xFF0A6E66)
internal val RoomPrimarySoft = Color(0xFFDDF3F0)
internal val RoomBackground = Color(0xFFF4F6F5)
internal val RoomBorder = Color(0xFFE3E8E6)
internal val RoomOutline = Color(0xFFD5DEDA)
internal val RoomTextPrimary = Color(0xFF111A18)
internal val RoomTextSecondary = Color(0xFF4F5B58)
internal val RoomError = Color(0xFFDC2626)
internal val RoomAccent2Soft = Color(0xFFE3ECFD)
internal val RoomAccent3Soft = Color(0xFFFBF0DC)
internal val RoomAccent5Soft = Color(0xFFEEE9FC)

internal val RoomLexend = FontFamily(
    Font(R.font.lexend_medium, FontWeight.Medium),
    Font(R.font.lexend_semibold, FontWeight.SemiBold),
)

internal val RoomTitleStyle = TextStyle(
    fontFamily = RoomLexend,
    fontWeight = FontWeight.SemiBold,
    fontSize = 24.sp,
    lineHeight = 30.sp,
)

internal val RoomSectionStyle = TextStyle(
    fontFamily = RoomLexend,
    fontWeight = FontWeight.Medium,
    fontSize = 20.sp,
    lineHeight = 28.sp,
)

internal val RoomBodyStyle = TextStyle(
    fontFamily = Manrope,
    fontSize = 18.sp,
    lineHeight = 28.sp,
    fontWeight = FontWeight.Normal,
)

internal val RoomCaptionStyle = TextStyle(
    fontFamily = Manrope,
    fontSize = 13.sp,
    lineHeight = 18.sp,
    fontWeight = FontWeight.Medium,
)

internal val RoomLabelStyle = TextStyle(
    fontFamily = Manrope,
    fontSize = 15.sp,
    lineHeight = 20.sp,
    fontWeight = FontWeight.SemiBold,
)

internal val RoomButtonStyle = TextStyle(
    fontFamily = Manrope,
    fontSize = 16.sp,
    lineHeight = 22.sp,
    fontWeight = FontWeight.SemiBold,
)

internal enum class RoomTab(val label: String) {
    MATERI("Materi"),
    KUIS("Kuis"),
    PENGUMUMAN("Pengumuman"),
}

internal data class RoomSubjectUi(
    val id: String,
    val name: String,
    val topicCount: Int,
    val quizCount: Int,
    val panelColor: Color,
    val illustrationRes: Int,
)

internal data class RoomQuizUi(
    val id: String,
    val title: String,
    val subjectName: String,
    val questionCount: Int,
    val statusText: String,
    val isDone: Boolean,
)

internal data class RoomOptionUi(
    val key: String,
    val text: String,
)

/**
 * Full-height screen: solid primary header on top, white sheet with 24dp top corners
 * overlapping the header by 24dp.
 */
@Composable
internal fun RoomSheetScaffold(
    header: @Composable () -> Unit,
    sheetContent: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .navigationBarsPadding(),
    ) {
        header()
        Column(
            modifier = Modifier
                .weight(1f)
                .offset(y = (-24).dp)
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .background(Color.White),
            content = sheetContent,
        )
    }
}

@Composable
internal fun RoomSolidHeader(
    title: String,
    onBack: () -> Unit,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(RoomPrimaryPressed)
            .statusBarsPadding()
            .padding(start = 8.dp, end = 8.dp, top = 4.dp, bottom = 36.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack, modifier = Modifier.gazeTarget { onBack() }) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Kembali",
                tint = Color.White,
            )
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 4.dp),
        ) {
            Text(
                text = title,
                style = TextStyle(
                    fontFamily = RoomLexend,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 18.sp,
                    lineHeight = 24.sp,
                ),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = RoomCaptionStyle.copy(fontSize = 13.sp, lineHeight = 18.sp),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        trailing?.invoke()
    }
}

@Composable
internal fun RoomTabRow(
    selected: RoomTab,
    onSelect: (RoomTab) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth()) {
            RoomTab.entries.forEach { tab ->
                val isSelected = tab == selected
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                        .gazeTarget { onSelect(tab) }
                        .clickable { onSelect(tab) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = tab.label,
                            style = RoomLabelStyle,
                            color = if (isSelected) RoomTextPrimary else RoomTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .background(if (isSelected) RoomPrimary else Color.Transparent),
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(RoomBorder),
        )
    }
}

@Composable
internal fun RoomEmptyState(
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    illustration: Int? = null,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (illustration != null) {
            Image(
                painter = painterResource(illustration),
                contentDescription = null,
                modifier = Modifier.size(120.dp),
            )
            Spacer(Modifier.height(16.dp))
        }
        Text(
            text = title,
            style = RoomSectionStyle,
            color = RoomTextPrimary,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = body,
            style = RoomBodyStyle,
            color = RoomTextSecondary,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
internal fun RoomPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .gazeTarget(enabled = enabled) { if (enabled) onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = RoomPrimaryPressed,
            contentColor = Color.White,
            disabledContainerColor = RoomOutline,
            disabledContentColor = RoomTextSecondary,
        ),
        elevation = null,
    ) {
        Text(text = text, style = RoomButtonStyle)
    }
}
