package com.example.ocula_app.core.gaze.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ocula_app.core.gaze.model.DwellState
import com.example.ocula_app.core.gaze.model.GazeSample
import com.example.ocula_app.core.gaze.model.GazeStatus

/**
 * Overlay Jetpack Compose untuk menggambar kursor pandangan mata (Gaze Cursor)
 * dan indikator visual Dwell Selection (progress ring & feedback pemicuan).
 *
 * @param gazeSample Sampel data gaze terkini.
 * @param dwellState Status dwell selection terkini dari DwellDetector.
 * @param modifier Modifier layout overlay.
 * @param enabled Menentukan apakah kursor dan indikator dwell ditampilkan.
 * @param drawCursor Menentukan apakah kursor visual (lingkaran putih/warna utama) digambar.
 * @param cursorRadiusDp Radius kursor dalam DP.
 * @param cursorColor Warna kursor utama.
 * @param targetingColor Warna indikator progress dwell saat menatap target.
 * @param triggeredColor Warna animasi kilat saat target berhasil dipilih.
 * @param content Konten UI utama yang berada di bawah overlay.
 */
@Composable
fun GazeCursorOverlay(
    gazeSample: GazeSample,
    dwellState: DwellState,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    drawCursor: Boolean = true,
    cursorRadiusDp: Dp = 12.dp,
    cursorColor: Color = MaterialTheme.colorScheme.primary,
    targetingColor: Color = MaterialTheme.colorScheme.tertiary,
    triggeredColor: Color = MaterialTheme.colorScheme.secondary,
    content: @Composable () -> Unit
) {
    Box(modifier = modifier.fillMaxSize()) {
        content()

        if (enabled && gazeSample.status == GazeStatus.TRACKING && !gazeSample.isBlinking) {
            val animatedProgress by animateFloatAsState(
                targetValue = (dwellState as? DwellState.Targeting)?.progress ?: 0f,
                animationSpec = tween(durationMillis = 50),
                label = "dwell_progress"
            )

            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(gazeSample.point.x, gazeSample.point.y)
                val cursorRadiusPx = cursorRadiusDp.toPx()

                // 1. Gambar Ring Progress Dwell jika sedang menatap target
                if (dwellState is DwellState.Targeting && animatedProgress > 0f) {
                    val ringRadiusPx = cursorRadiusPx * 2.2f
                    val sweepAngle = 360f * animatedProgress

                    drawArc(
                        color = targetingColor,
                        startAngle = -90f,
                        sweepAngle = sweepAngle,
                        useCenter = false,
                        topLeft = Offset(center.x - ringRadiusPx, center.y - ringRadiusPx),
                        size = Size(ringRadiusPx * 2, ringRadiusPx * 2),
                        style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                // 2. Gambar Indikator Terpemicu (Pulse/Flash effect)
                if (dwellState is DwellState.Triggered) {
                    val pulseRadiusPx = cursorRadiusPx * 2.5f
                    drawCircle(
                        color = triggeredColor.copy(alpha = 0.4f),
                        radius = pulseRadiusPx,
                        center = center
                    )
                }

                // 3. Gambar Kursor Pusat Gaze (Dot)
                if (drawCursor) {
                    drawCircle(
                        color = Color.White.copy(alpha = 0.8f),
                        radius = cursorRadiusPx + 2.dp.toPx(),
                        center = center
                    )
                    drawCircle(
                        color = cursorColor,
                        radius = cursorRadiusPx,
                        center = center
                    )
                }
            }
        }
    }
}
