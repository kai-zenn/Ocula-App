package com.example.ocula_app.feature.teacher.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement as ArrangementAlias
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ocula_app.R
import com.example.ocula_app.ui.components.OculaButtonLabelStyle
import com.example.ocula_app.ui.components.OculaSectionStyle
import com.example.ocula_app.ui.components.TeacherBottomBar
import com.example.ocula_app.ui.components.TeacherTab
import com.example.ocula_app.ui.theme.Error
import com.example.ocula_app.ui.theme.Lexend
import com.example.ocula_app.ui.theme.Manrope
import com.example.ocula_app.ui.theme.OculaBody
import com.example.ocula_app.ui.theme.OculaLabel
import com.example.ocula_app.ui.theme.OculaRadius
import com.example.ocula_app.ui.theme.OculaTheme
import com.example.ocula_app.ui.theme.Outline
import com.example.ocula_app.ui.theme.PrimarySoft
import com.example.ocula_app.ui.theme.PrimaryPressed
import com.example.ocula_app.ui.theme.Surface as SurfaceColor
import com.example.ocula_app.ui.theme.TextPrimary
import com.example.ocula_app.ui.theme.TextSecondary

// Layar T9 Profil Pengajar, mengikuti HTML Stitch code_9db8e6.html dan screenshot.

private val ErrorPressedColor = Color(0xFFB91C1C)

private val HeaderTitleStyle = TextStyle(
    fontFamily = Lexend,
    fontWeight = FontWeight.SemiBold,
    fontSize = 18.sp,
    lineHeight = 24.sp,
    color = Color.White,
)

private val ProfileTitleStyle = TextStyle(
    fontFamily = Lexend,
    fontWeight = FontWeight.SemiBold,
    fontSize = 22.sp,
    lineHeight = 28.sp,
    color = TextPrimary,
)

@Composable
fun TeacherProfileScreen(
    displayName: String,
    email: String,
    onNavigateToRuang: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showLogoutDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            TeacherBottomBar(
                selected = TeacherTab.PROFIL,
                onRuangClick = onNavigateToRuang,
                onProfilClick = {},
            )
        },
    ) { innerPadding ->
        ProfileContent(
            displayName = displayName,
            email = email,
            onLogoutClick = { showLogoutDialog = true },
            modifier = Modifier.padding(innerPadding),
        )
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            shape = OculaRadius.Dialog,
            containerColor = SurfaceColor,
            title = { Text(text = "Keluar dari akun?", style = ProfileTitleStyle) },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Error, contentColor = Color.White),
                ) {
                    Text(text = "Keluar", style = OculaButtonLabelStyle)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text(text = "Batal", style = OculaButtonLabelStyle.copy(color = TextSecondary))
                }
            },
        )
    }
}

@Composable
private fun ProfileContent(
    displayName: String,
    email: String,
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    var headerHeightPx by remember { mutableIntStateOf(0) }
    val sheetTop = with(density) { (headerHeightPx.toDp() - 24.dp).coerceAtLeast(0.dp) }

    Box(modifier = modifier.fillMaxSize().background(PrimaryPressed)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .onSizeChanged { headerHeightPx = it.height }
                .padding(start = 20.dp, top = 4.dp, end = 20.dp, bottom = 36.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = painterResource(R.drawable.logo_ocula_mark_white),
                contentDescription = "Ocula",
                modifier = Modifier.size(32.dp),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(text = "Profil", style = HeaderTitleStyle)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = sheetTop)
                .clip(OculaRadius.Sheet)
                .background(SurfaceColor)
                .padding(start = 20.dp, top = 32.dp, end = 20.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(PrimarySoft),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(R.drawable.ill_akun),
                        contentDescription = null,
                        modifier = Modifier.size(96.dp),
                    )
                }
                Text(text = "Pengajar", style = ProfileTitleStyle)
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Outline, RoundedCornerShape(16.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                ProfileField(label = "Nama tampilan", value = displayName.ifBlank { "-" })
                ProfileField(label = "Email", value = email.ifBlank { "-" })
            }

            Spacer(modifier = Modifier.weight(1f))

            OutlinedButton(
                onClick = onLogoutClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.5.dp, Error),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorPressedColor),
            ) {
                Text(text = "Keluar", style = OculaButtonLabelStyle)
            }
        }
    }
}

@Composable
private fun ProfileField(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(text = label, style = OculaLabel.copy(color = TextSecondary))
        Text(text = value, style = OculaBody)
    }
}

@Preview(name = "T9 Profil Pengajar", showBackground = true)
@Composable
private fun TeacherProfilePreview() {
    OculaTheme {
        TeacherProfileScreen(
            displayName = "Pengajar",
            email = "pengajar@contoh.id",
            onNavigateToRuang = {},
            onLogout = {},
        )
    }
}
