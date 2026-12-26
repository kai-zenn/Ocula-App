package com.example.ocula_app.feature.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Icon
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ocula_app.R
import com.example.ocula_app.core.navigation.signOutNoticeMessage
import com.example.ocula_app.domain.model.SignOutReason
import com.example.ocula_app.ui.components.AppButton
import com.example.ocula_app.ui.components.OculaTextureSheetScreen
import com.example.ocula_app.ui.theme.Error
import com.example.ocula_app.ui.theme.ErrorSoft
import com.example.ocula_app.ui.theme.OculaBody
import com.example.ocula_app.ui.theme.OculaSection
import com.example.ocula_app.ui.theme.OculaTheme
import com.example.ocula_app.ui.theme.Outline
import com.example.ocula_app.ui.theme.Primary
import com.example.ocula_app.ui.theme.PrimaryPressed
import com.example.ocula_app.ui.theme.PrimarySoft
import com.example.ocula_app.ui.theme.Surface

private const val ROLE_PENGAJAR = "pengajar"
private const val ROLE_PELAJAR = "pelajar"

/**
 * Layar pemilihan peran: dua kartu pilihan peran (Pengajar dan Pelajar) serta tombol Lanjut.
 * Pengajar menuju layar masuk guru, Pelajar menuju layar masuk siswa.
 */
@Composable
fun RoleSelectionScreen(
    signOutReason: SignOutReason,
    onNavigateToTeacherLogin: () -> Unit,
    onNavigateToTeacherRegister: () -> Unit,
    onNavigateToStudentLogin: () -> Unit,
    onNavigateToStudentRegister: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val notice = signOutNoticeMessage(signOutReason)
    val isLoggedOutNotice = signOutReason == SignOutReason.LOGGED_OUT
    var selectedRole by rememberSaveable { mutableStateOf<String?>(null) }

    OculaTextureSheetScreen(
        title = "Pilih peranmu",
        modifier = modifier,
        headerHeight = 320.dp,
        headerBottomPadding = 48.dp,
        headerTopContent = {
            Image(
                painter = painterResource(R.drawable.logo_ocula_lockup_white),
                contentDescription = "Ocula",
                modifier = Modifier.height(52.dp),
            )
        },
    ) {
        if (notice != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (isLoggedOutNotice) PrimarySoft else ErrorSoft)
                    .padding(16.dp),
            ) {
                Text(
                    text = notice,
                    style = OculaBody.copy(
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        color = if (isLoggedOutNotice) PrimaryPressed else Error,
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            RoleCard(
                title = "Pengajar",
                illustration = R.drawable.ill_ruang_belajar,
                selected = selectedRole == ROLE_PENGAJAR,
                onClick = { selectedRole = ROLE_PENGAJAR },
                modifier = Modifier.weight(1f),
            )
            RoleCard(
                title = "Pelajar",
                illustration = R.drawable.ill_siswa,
                selected = selectedRole == ROLE_PELAJAR,
                onClick = { selectedRole = ROLE_PELAJAR },
                modifier = Modifier.weight(1f),
            )
        }

        AppButton(
            text = "Lanjut",
            enabled = selectedRole != null,
            onClick = {
                when (selectedRole) {
                    ROLE_PENGAJAR -> onNavigateToTeacherLogin()
                    ROLE_PELAJAR -> onNavigateToStudentLogin()
                }
            },
        )
    }
}

@Composable
private fun RoleCard(
    title: String,
    illustration: Int,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(16.dp)

    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 176.dp)
            .clip(shape)
            .background(if (selected) PrimarySoft else Surface)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) Primary else Outline,
                shape = shape,
            )
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.RadioButton,
            )
            .padding(16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Image(
                painter = painterResource(illustration),
                contentDescription = null,
                modifier = Modifier.size(120.dp),
            )
            Text(
                text = title,
                style = OculaSection,
            )
        }

        if (selected) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = Primary,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(24.dp),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun RoleSelectionScreenPreview() {
    OculaTheme {
        RoleSelectionScreen(
            signOutReason = SignOutReason.NONE,
            onNavigateToTeacherLogin = {},
            onNavigateToTeacherRegister = {},
            onNavigateToStudentLogin = {},
            onNavigateToStudentRegister = {},
        )
    }
}
