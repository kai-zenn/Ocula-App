package com.example.ocula_app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ocula_app.ui.theme.*

enum class AppButtonVariant {
    Primary,
    SecondaryPrimary,
    SecondaryNeutral,
    DestructiveOutlined,
    DestructiveFilled,
}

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
    val baseModifier = modifier
        .then(if (fillMaxWidth) Modifier.fillMaxWidth() else Modifier)
        .defaultMinSize(minHeight = minHeight)

    val isEnabled = enabled && !isLoading

    val containerColor = when (variant) {
        AppButtonVariant.Primary -> if (isEnabled) PrimaryPressed else Border
        AppButtonVariant.DestructiveFilled -> if (isEnabled) Error else Border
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

    Button(
        onClick = onClick,
        enabled = isEnabled,
        shape = shape,
        border = borderStroke,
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