package com.example.ocula_app.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.background
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.MeetingRoom
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.ocula_app.ui.theme.OculaLabel
import com.example.ocula_app.ui.theme.PrimaryPressed
import com.example.ocula_app.ui.theme.Surface as SurfaceColor
import com.example.ocula_app.ui.theme.TextSecondary

enum class TeacherTab { RUANG, PROFIL }

/** Bottom navigation guru (Ruang | Profil), 80dp, sesuai HTML T1 dan T9. */
@Composable
fun TeacherBottomBar(
    selected: TeacherTab,
    onRuangClick: () -> Unit,
    onProfilClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(SurfaceColor)
            .navigationBarsPadding()
            .height(80.dp),
    ) {
        TeacherBottomBarItem(
            label = "Ruang",
            icon = Icons.Rounded.MeetingRoom,
            selected = selected == TeacherTab.RUANG,
            onClick = onRuangClick,
            modifier = Modifier.weight(1f),
        )
        TeacherBottomBarItem(
            label = "Profil",
            icon = Icons.Rounded.AccountCircle,
            selected = selected == TeacherTab.PROFIL,
            onClick = onProfilClick,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun TeacherBottomBarItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tint = if (selected) PrimaryPressed else TextSecondary
    Column(
        modifier = modifier
            .fillMaxHeight()
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = label, style = OculaLabel.copy(color = tint))
    }
}
