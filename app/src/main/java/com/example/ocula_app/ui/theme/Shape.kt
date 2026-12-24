package com.example.ocula_app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

object OculaRadius {
    val Small = RoundedCornerShape(12.dp)
    val Button = RoundedCornerShape(14.dp)
    val Card = RoundedCornerShape(16.dp)
    val Sheet = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    val Dialog = RoundedCornerShape(24.dp)
}

val OculaShapes = Shapes(
    small = OculaRadius.Small,
    medium = OculaRadius.Card,
    large = OculaRadius.Dialog
)
