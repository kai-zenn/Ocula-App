package com.example.ocula_app.feature.student.profile

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ocula_app.R
import com.example.ocula_app.ui.components.AppButton
import com.example.ocula_app.ui.components.AppButtonVariant
import com.example.ocula_app.ui.components.OculaConfirmDialog
import com.example.ocula_app.ui.components.OculaTopAppBar
import com.example.ocula_app.ui.components.StudentBottomBar
import com.example.ocula_app.ui.components.StudentRootTab
import com.example.ocula_app.ui.theme.Background
import com.example.ocula_app.ui.theme.Manrope
import com.example.ocula_app.ui.theme.OculaTheme
import com.example.ocula_app.ui.theme.PlusJakartaSans
import com.example.ocula_app.ui.theme.PrimarySoft
import com.example.ocula_app.ui.theme.PrimaryPressed
import com.example.ocula_app.ui.theme.TextPrimary
import com.example.ocula_app.ui.theme.TextSecondary

/**
 * Layar profil pelajar: menampilkan avatar, nama akun pelajar, dan tombol untuk keluar dari akun.
 */
@Composable
fun StudentProfileScreen(
    displayName: String,
    onNavigateToRuang: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showLogoutDialog by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        containerColor = Background,
        topBar = { OculaTopAppBar(title = "Profil") },
        bottomBar = {
            StudentBottomBar(
                selected = StudentRootTab.PROFIL,
                onRuangClick = onNavigateToRuang,
                onProfilClick = {},
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(PrimarySoft),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(R.drawable.ill_akun),
                    contentDescription = null,
                    modifier = Modifier.size(96.dp),
                )
            }

            Text(
                text = displayName.ifBlank { "Pelajar" },
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                lineHeight = 28.sp,
                color = TextPrimary,
                textAlign = TextAlign.Center,
            )
            Text(
                text = "Pelajar",
                fontFamily = Manrope,
                fontSize = 16.sp,
                lineHeight = 24.sp,
                color = TextSecondary,
            )

            Spacer(modifier = Modifier.height(24.dp))

            AppButton(
                text = "Keluar",
                onClick = { showLogoutDialog = true },
                variant = AppButtonVariant.DestructiveOutlined,
                minHeight = 56.dp,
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

@Preview(showBackground = true)
@Composable
private fun StudentProfileScreenPreview() {
    OculaTheme {
        StudentProfileScreen(
            displayName = "Ahmad Siswa",
            onNavigateToRuang = {},
            onLogout = {},
        )
    }
}
