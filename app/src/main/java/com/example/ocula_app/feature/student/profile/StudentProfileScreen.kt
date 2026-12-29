package com.example.ocula_app.feature.student.profile

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ocula_app.core.gaze.ui.gazeTarget
import com.example.ocula_app.feature.student.calibration.CalibrationButton
import com.example.ocula_app.feature.student.calibration.CalibrationButtonStyle
import com.example.ocula_app.ui.components.AppButton
import com.example.ocula_app.ui.components.AppButtonVariant
import com.example.ocula_app.ui.components.OculaConfirmDialog
import com.example.ocula_app.ui.components.StudentBottomBar
import com.example.ocula_app.ui.components.StudentRootTab
import com.example.ocula_app.ui.theme.Lexend
import com.example.ocula_app.ui.theme.Manrope
import com.example.ocula_app.ui.theme.OculaTheme
import com.example.ocula_app.ui.theme.PlusJakartaSans
import com.example.ocula_app.ui.theme.Primary
import com.example.ocula_app.ui.theme.PrimaryPressed
import com.example.ocula_app.ui.theme.PrimarySoft
import com.example.ocula_app.ui.theme.Surface
import com.example.ocula_app.ui.theme.TextPrimary
import com.example.ocula_app.ui.theme.TextSecondary

/**
 * Layar profil pelajar: avatar, nama, tombol kalibrasi, dan tombol untuk keluar dari akun.
 *
 * [isCalibrated] bernilai null selama status kalibrasi belum terbaca, sehingga tombol kalibrasi belum tampil.
 * [onNavigateToCalibration] menerima `recalibrate`: true jika pelajar sudah pernah kalibrasi.
 */
@Composable
fun StudentProfileScreen(
    displayName: String,
    isCalibrated: Boolean?,
    onNavigateToRuang: () -> Unit,
    onNavigateToCalibration: (recalibrate: Boolean) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showLogoutDialog by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        containerColor = Surface,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            StudentBottomBar(
                selected = StudentRootTab.PROFIL,
                onRuangClick = onNavigateToRuang,
                onProfilClick = {},
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            ProfileHeader(
                onBackClick = onNavigateToRuang,
                modifier = Modifier.align(Alignment.TopCenter),
            )
            ProfileSheet(
                displayName = displayName,
                isCalibrated = isCalibrated,
                onCalibrationClick = { recalibrate -> onNavigateToCalibration(recalibrate) },
                onLogoutClick = { showLogoutDialog = true },
            )
        }
    }

    if (showLogoutDialog) {
        OculaConfirmDialog(
            title = "Keluar dari akun?",
            message = "Kamu perlu masuk lagi untuk membuka ruangmu.",
            confirmLabel = "Keluar",
            onConfirm = {
                showLogoutDialog = false
                onLogout()
            },
            onDismiss = { showLogoutDialog = false },
        )
    }
}

/**
 * Header solid Primary Pressed setinggi 88dp (di luar status bar), dengan panah kembali dan judul "Profil".
 */
@Composable
private fun ProfileHeader(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(PrimaryPressed)
            .statusBarsPadding()
            .padding(start = 8.dp, top = 4.dp, end = 20.dp, bottom = 36.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(
            onClick = onBackClick,
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(16.dp))
                .gazeTarget { onBackClick() },
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Kembali",
                tint = Color.White,
                modifier = Modifier.size(24.dp),
            )
        }
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = "Profil",
            fontFamily = Lexend,
            fontWeight = FontWeight.SemiBold,
            fontSize = 18.sp,
            lineHeight = 24.75.sp,
            color = Color.White,
        )
    }
}

/**
 * Lembar putih dengan sudut atas membulat 24dp yang menimpa 24dp bagian bawah header.
 */
@Composable
private fun ProfileSheet(
    displayName: String,
    isCalibrated: Boolean?,
    onCalibrationClick: (recalibrate: Boolean) -> Unit,
    onLogoutClick: () -> Unit,
) {
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = statusBarTop + 64.dp)
            .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
            .background(Surface)
            .padding(horizontal = 20.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        ProfileAvatar()

        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = displayName.ifBlank { "Pelajar" },
            fontFamily = PlusJakartaSans,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            lineHeight = 28.sp,
            color = TextPrimary,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Pelajar",
            fontFamily = Manrope,
            fontSize = 16.sp,
            lineHeight = 24.sp,
            color = TextSecondary,
            textAlign = TextAlign.Center,
        )

        if (isCalibrated != null) {
            Spacer(modifier = Modifier.height(24.dp))
            CalibrationSection(
                isCalibrated = isCalibrated,
                onClick = { onCalibrationClick(isCalibrated) },
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
        AppButton(
            text = "Keluar",
            onClick = onLogoutClick,
            variant = AppButtonVariant.DestructiveOutlined,
            minHeight = 56.dp,
        )
    }
}

/**
 * Tombol kalibrasi di profil. Pelajar yang sudah kalibrasi melihat "Kalibrasi ulang" (outline),
 * pelajar yang belum melihat "Kalibrasi" (filled).
 */
@Composable
private fun CalibrationSection(
    isCalibrated: Boolean,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (isCalibrated) {
            CalibrationButton(
                text = "Kalibrasi ulang",
                onClick = onClick,
                icon = Icons.Rounded.Visibility,
                style = CalibrationButtonStyle.Outlined,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Gunakan jika arah pandanganmu terasa meleset.",
                fontFamily = Manrope,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                color = TextSecondary.copy(alpha = 0.85f),
                textAlign = TextAlign.Center,
            )
        } else {
            CalibrationButton(
                text = "Kalibrasi",
                onClick = onClick,
                icon = Icons.Rounded.Visibility,
                style = CalibrationButtonStyle.Filled,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Kalibrasi agar pandanganmu terbaca.",
                fontFamily = Manrope,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                color = TextSecondary.copy(alpha = 0.85f),
                textAlign = TextAlign.Center,
            )
        }
    }
}

/**
 * Avatar 96dp berbentuk lingkaran Primary Soft dengan ilustrasi pelajar 64dp di tengahnya.
 */
@Composable
private fun ProfileAvatar() {
    Canvas(
        modifier = Modifier
            .size(96.dp)
            .clip(CircleShape)
            .background(PrimarySoft),
    ) {
        val scale = 64.dp.toPx() / 96f
        val offset = (size.width - 64.dp.toPx()) / 2f

        withTransform({
            translate(left = offset, top = offset)
            scale(scaleX = scale, scaleY = scale, pivot = Offset.Zero)
        }) {
            drawCircle(color = Primary, radius = 13f, center = Offset(48f, 36f))

            val body = Path().apply {
                moveTo(24f, 72f)
                cubicTo(24f, 58.7452f, 34.7452f, 48f, 48f, 48f)
                cubicTo(61.2548f, 48f, 72f, 58.7452f, 72f, 72f)
                lineTo(72f, 76f)
                lineTo(24f, 76f)
                close()
            }
            drawPath(path = body, color = PrimaryPressed)

            drawCircle(color = AvatarBadgeBlue, radius = 10f, center = Offset(64f, 64f))
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(59f, 62f),
                size = androidx.compose.ui.geometry.Size(10f, 4f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(2f, 2f),
            )
        }
    }
}

private val AvatarBadgeBlue = Color(0xFF2F6FDB)

@Preview(showBackground = true)
@Composable
private fun StudentProfileScreenPreview() {
    OculaTheme {
        StudentProfileScreen(
            displayName = "Ahmad Siswa",
            isCalibrated = false,
            onNavigateToRuang = {},
            onNavigateToCalibration = {},
            onLogout = {},
        )
    }
}
