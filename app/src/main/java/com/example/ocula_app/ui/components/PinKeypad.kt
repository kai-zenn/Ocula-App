package com.example.ocula_app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Backspace
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.ocula_app.ui.theme.OculaSection
import com.example.ocula_app.ui.theme.Outline
import com.example.ocula_app.ui.theme.PrimarySoft
import com.example.ocula_app.ui.theme.Surface
import com.example.ocula_app.ui.theme.TextPrimary

/**
 * Keypad PIN numerik: susunan 3×4 dengan tombol berukuran 80dp dan sudut melengkung 16dp.
 * Tombol yang ditekan secara visual berubah warna secara responsif.
 */
@Composable
fun OculaPinKeypad(
    onDigitClick: (Char) -> Unit,
    onBackspaceClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val digitRows = listOf(
        listOf('1', '2', '3'),
        listOf('4', '5', '6'),
        listOf('7', '8', '9'),
    )

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        digitRows.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                row.forEach { digit ->
                    OculaPinKey(
                        enabled = enabled,
                        onClick = { onDigitClick(digit) },
                        label = digit.toString(),
                    )
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            Spacer(modifier = Modifier.size(80.dp))
            OculaPinKey(
                enabled = enabled,
                onClick = { onDigitClick('0') },
                label = "0",
            )
            OculaPinKey(
                enabled = enabled,
                onClick = onBackspaceClick,
                icon = Icons.Rounded.Backspace,
                a11yLabel = "Hapus satu angka",
            )
        }
    }
}

@Composable
private fun OculaPinKey(
    enabled: Boolean,
    onClick: () -> Unit,
    label: String? = null,
    icon: ImageVector? = null,
    a11yLabel: String? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val keyShape = RoundedCornerShape(16.dp)

    Box(
        modifier = Modifier
            .size(80.dp)
            .clip(keyShape)
            .background(if (isPressed && enabled) PrimarySoft else Surface)
            .border(1.dp, Outline, keyShape)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .then(
                if (a11yLabel != null) {
                    Modifier.semantics { contentDescription = a11yLabel }
                } else {
                    Modifier
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (label != null) {
            Text(text = label, style = OculaSection)
        }
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = TextPrimary,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}
