package com.example.ocula_app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ocula_app.ui.theme.Background
import com.example.ocula_app.ui.theme.Manrope
import com.example.ocula_app.ui.theme.Outline
import com.example.ocula_app.ui.theme.SuccessSoft
import com.example.ocula_app.ui.theme.TextPrimary

/**
 * Chip status yang tidak bisa diklik.
 * Selesai memakai latar hijau lembut, belum dikerjakan memakai latar netral.
 */
@Composable
fun OculaStatusChip(
    text: String,
    done: Boolean,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(8.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(if (done) SuccessSoft else Background)
            .border(1.dp, if (done) SuccessSoft else Outline, shape)
            .padding(horizontal = 10.dp, vertical = 6.dp),
    ) {
        Text(
            text = text,
            fontFamily = Manrope,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            lineHeight = 18.sp,
            color = TextPrimary,
        )
    }
}
