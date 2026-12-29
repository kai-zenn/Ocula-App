package com.example.ocula_app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.ocula_app.ui.theme.Border
import com.example.ocula_app.core.gaze.ui.gazeTarget
import com.example.ocula_app.ui.theme.OculaLabelStudent
import com.example.ocula_app.ui.theme.PrimaryPressed
import com.example.ocula_app.ui.theme.Surface
import com.example.ocula_app.ui.theme.TextSecondary

/** Tab root sisi pelajar. Bottom bar hanya tampil di layar root (Ruang saya dan Profil). */
enum class StudentRootTab { RUANG, PROFIL }

/**
 * Bottom navigation bar siswa: setinggi 80dp dengan dua tab navigasi utama (Ruang Saya dan Profil).
 * Tab aktif menggunakan warna penekanan utama dan ikon terisi.
 */
@Composable
fun StudentBottomBar(
    selected: StudentRootTab,
    onRuangClick: () -> Unit,
    onProfilClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Surface)
            .windowInsetsPadding(WindowInsets.navigationBars),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(Border),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp),
        ) {
            StudentBottomBarItem(
                label = "Ruang",
                selected = selected == StudentRootTab.RUANG,
                selectedIcon = Icons.Rounded.Groups,
                unselectedIcon = Icons.Outlined.Groups,
                onClick = onRuangClick,
                modifier = Modifier.weight(1f),
            )
            StudentBottomBarItem(
                label = "Profil",
                selected = selected == StudentRootTab.PROFIL,
                selectedIcon = Icons.Rounded.AccountCircle,
                unselectedIcon = Icons.Outlined.AccountCircle,
                onClick = onProfilClick,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun StudentBottomBarItem(
    label: String,
    selected: Boolean,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tint = if (selected) PrimaryPressed else TextSecondary

    Column(
        modifier = modifier
            .fillMaxHeight()
            .gazeTarget { onClick() }
            .clickable(role = Role.Tab, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = if (selected) selectedIcon else unselectedIcon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(24.dp),
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = OculaLabelStudent.copy(color = tint),
        )
    }
}
