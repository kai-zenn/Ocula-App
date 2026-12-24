package com.example.ocula_app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val OculaLightColorScheme = lightColorScheme(
    primary = Primary,
    onPrimary = Color.White,
    primaryContainer = PrimarySoft,
    onPrimaryContainer = PrimaryPressed,
    background = Background,
    onBackground = TextPrimary,
    surface = Surface,
    onSurface = TextPrimary,
    surfaceVariant = Background,
    onSurfaceVariant = TextSecondary,
    outline = Border,
    error = Error,
    onError = Color.White,
    errorContainer = ErrorSoft,
    onErrorContainer = Error
)

@Composable
fun OculaTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = OculaLightColorScheme,
        typography = OculaTypography,
        shapes = OculaShapes,
        content = content
    )
}

@Composable
fun OculaAppTheme(
    content: @Composable () -> Unit
) {
    OculaTheme(content = content)
}
