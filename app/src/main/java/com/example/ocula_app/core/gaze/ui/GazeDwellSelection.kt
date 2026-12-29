package com.example.ocula_app.core.gaze.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Rect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ocula_app.core.gaze.dwell.DwellDetector
import com.example.ocula_app.core.gaze.dwell.DwellDetectorConfig
import com.example.ocula_app.core.gaze.model.DwellState
import com.example.ocula_app.core.gaze.model.DwellTarget
import com.example.ocula_app.core.gaze.model.GazeRect
import com.example.ocula_app.core.gaze.source.GazeSource
import com.example.ocula_app.core.gaze.ui.GazeCursorOverlay

/**
 * Menghubungkan pandangan mata ke sekumpulan target (pilihan jawaban) memakai DwellDetector.
 *
 * - [targetKeys] adalah id target yang aktif (misalnya huruf opsi A, B, C, D).
 * - [content] menerima callback untuk melaporkan posisi tiap target di layar.
 * - [onTriggered] dipanggil sekali setiap kali dwell berhasil; pemanggil memakai jalur
 *   yang sama dengan tap biasa.
 */
@Composable
fun GazeDwellSelection(
    source: GazeSource,
    targetKeys: List<String>,
    enabled: Boolean,
    onTriggered: (String) -> Unit,
    drawCursor: Boolean = true,
    content: @Composable ((String, Rect) -> Unit) -> Unit,
) {
    val gazeSample by source.gazeFlow.collectAsStateWithLifecycle()
    val bounds = remember { mutableStateMapOf<String, GazeRect>() }
    val runtime = remember { DwellRuntime() }
    val currentOnTriggered by rememberUpdatedState(onTriggered)
    var dwellState by remember { mutableStateOf<DwellState>(DwellState.Idle) }

    LaunchedEffect(gazeSample, targetKeys, enabled) {
        if (!enabled) {
            runtime.detector.reset()
            runtime.wasTriggered = false
            dwellState = DwellState.Idle
            return@LaunchedEffect
        }
        val targets = targetKeys.mapNotNull { key ->
            bounds[key]?.let { DwellTarget(id = key, bounds = it) }
        }
        val state = runtime.detector.processSample(gazeSample, targets)
        dwellState = state
        val triggeredNow = state is DwellState.Triggered
        if (state is DwellState.Triggered && !runtime.wasTriggered) {
            currentOnTriggered(state.targetId)
        }
        runtime.wasTriggered = triggeredNow
    }

    GazeCursorOverlay(
        gazeSample = gazeSample,
        dwellState = dwellState,
        enabled = enabled,
        drawCursor = drawCursor,
    ) {
        content { key, rect ->
            bounds[key] = GazeRect(rect.left, rect.top, rect.right, rect.bottom)
        }
    }
}

private class DwellRuntime {
    val detector = DwellDetector(DwellDetectorConfig())
    var wasTriggered = false
}
