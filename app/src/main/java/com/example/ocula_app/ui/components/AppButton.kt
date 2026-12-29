package com.example.ocula_app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ocula_app.ui.theme.Border
import com.example.ocula_app.ui.theme.Disabled
import com.example.ocula_app.ui.theme.Error
import com.example.ocula_app.ui.theme.Manrope
import com.example.ocula_app.ui.theme.Outline
import com.example.ocula_app.ui.theme.Primary
import com.example.ocula_app.ui.theme.PrimaryPressed
import com.example.ocula_app.ui.theme.PrimarySoft
import com.example.ocula_app.ui.theme.TextPrimary
import com.example.ocula_app.core.gaze.ui.gazeTarget

enum class AppButtonVariant {
    Primary,
    SecondaryPrimary,
    SecondaryNeutral,
    DestructiveOutlined,
    DestructiveFilled,
}

/**
 * Tombol aplikasi. Saat ditekan: skala turun ke 0.97 dan warna berpindah
 * (Primary untuk tombol utama, Primary Soft untuk tombol outline).
 */
@Composable
fun AppButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: AppButtonVariant = AppButtonVariant.Primary,
    leadingIcon: ImageVector? = null,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    minHeight: Dp = 52.dp,
    fillMaxWidth: Boolean = true,
) {
    val shape = RoundedCornerShape(16.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val isEnabled = enabled && !isLoading
    val showPressed = isPressed && isEnabled

    val pressScale by animateFloatAsState(
        targetValue = if (showPressed) 0.97f else 1f,
        label = "appButtonPressScale",
    )

    val containerColor = when (variant) {
        AppButtonVariant.Primary -> when {
            !isEnabled -> Border
            showPressed -> Primary
            else -> PrimaryPressed
        }
        AppButtonVariant.DestructiveFilled -> if (isEnabled) Error else Border
        AppButtonVariant.SecondaryPrimary -> if (showPressed) PrimarySoft else Color.Transparent
        else -> Color.Transparent
    }

    val contentColor = when (variant) {
        AppButtonVariant.Primary,
        AppButtonVariant.DestructiveFilled -> if (isEnabled) Color.White else Disabled
        AppButtonVariant.SecondaryPrimary -> if (isEnabled) PrimaryPressed else Disabled
        AppButtonVariant.SecondaryNeutral -> if (isEnabled) TextPrimary else Disabled
        AppButtonVariant.DestructiveOutlined -> if (isEnabled) Error else Disabled
    }

    val borderStroke = when (variant) {
        AppButtonVariant.SecondaryPrimary -> BorderStroke(1.5.dp, if (isEnabled) PrimaryPressed else Border)
        AppButtonVariant.SecondaryNeutral -> BorderStroke(1.5.dp, Outline)
        AppButtonVariant.DestructiveOutlined -> BorderStroke(1.5.dp, if (isEnabled) Error else Border)
        else -> null
    }

    val baseModifier = modifier
        .then(if (fillMaxWidth) Modifier.fillMaxWidth() else Modifier)
        .defaultMinSize(minHeight = minHeight)
        .graphicsLayer {
            scaleX = pressScale
            scaleY = pressScale
        }
        .gazeTarget(enabled = isEnabled) { if (isEnabled) onClick() }

    Button(
        onClick = onClick,
        enabled = isEnabled,
        shape = shape,
        border = borderStroke,
        interactionSource = interactionSource,
        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = containerColor,
            disabledContentColor = contentColor,
        ),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
        modifier = baseModifier,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = contentColor,
                    strokeWidth = 2.dp,
                )
                Spacer(modifier = Modifier.width(8.dp))
            } else if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
            }

            Text(
                text = text,
                fontFamily = Manrope,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                lineHeight = 20.sp,
                color = contentColor,
            )
        }
    }
}
