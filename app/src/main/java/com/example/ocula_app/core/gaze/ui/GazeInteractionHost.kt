package com.example.ocula_app.core.gaze.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ocula_app.core.gaze.dwell.DwellDetector
import com.example.ocula_app.core.gaze.dwell.DwellDetectorConfig
import com.example.ocula_app.core.gaze.model.DwellState
import com.example.ocula_app.core.gaze.model.DwellTarget
import com.example.ocula_app.core.gaze.model.GazeRect
import com.example.ocula_app.core.gaze.source.GazeSource
import java.util.UUID

private data class RegisteredGazeTarget(
    val bounds: GazeRect,
    val enabled: Boolean,
    val onTriggered: () -> Unit,
)

private class GazeTargetRegistry {
    val targets = mutableStateMapOf<String, RegisteredGazeTarget>()

    fun update(
        id: String,
        bounds: GazeRect,
        enabled: Boolean,
        onTriggered: () -> Unit,
    ) {
        targets[id] = RegisteredGazeTarget(bounds, enabled, onTriggered)
    }

    fun remove(id: String) {
        targets.remove(id)
    }
}

private val LocalGazeTargetRegistry = staticCompositionLocalOf<GazeTargetRegistry?> { null }

/**
 * Gaze interaction layer for a whole screen graph. Controls opt in by using
 * [gazeTarget]; ordinary touch interaction remains available.
 */
@Composable
fun GazeInteractionHost(
    source: GazeSource,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    val sample by source.gazeFlow.collectAsStateWithLifecycle()
    val registry = remember { GazeTargetRegistry() }
    val detector = remember { DwellDetector(DwellDetectorConfig()) }
    var dwellState by remember { mutableStateOf<DwellState>(DwellState.Idle) }
    var lastTriggeredTarget by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(sample, enabled) {
        if (!enabled) {
            detector.reset()
            dwellState = DwellState.Idle
            lastTriggeredTarget = null
            return@LaunchedEffect
        }

        val targets = registry.targets.entries.mapNotNull { (id, target) ->
            if (target.enabled) DwellTarget(id = id, bounds = target.bounds) else null
        }
        val nextState = detector.processSample(sample, targets)
        dwellState = nextState
        val triggeredId = (nextState as? DwellState.Triggered)?.targetId
        if (triggeredId != null && triggeredId != lastTriggeredTarget) {
            registry.targets[triggeredId]?.onTriggered?.invoke()
        }
        lastTriggeredTarget = triggeredId
    }

    GazeCursorOverlay(
        gazeSample = sample,
        dwellState = dwellState,
        enabled = enabled,
    ) {
        CompositionLocalProvider(LocalGazeTargetRegistry provides registry) {
            content()
        }
    }
}

/** Registers a composable's window bounds as a dwell target while it is composed. */
fun Modifier.gazeTarget(
    enabled: Boolean = true,
    onTriggered: () -> Unit,
): Modifier = composed {
    val registry = LocalGazeTargetRegistry.current
    val id = remember { UUID.randomUUID().toString() }
    val currentEnabled by rememberUpdatedState(enabled)
    val currentOnTriggered by rememberUpdatedState(onTriggered)

    DisposableEffect(registry, id) {
        onDispose { registry?.remove(id) }
    }

    if (registry == null) {
        this
    } else {
        this.onGloballyPositioned { coordinates ->
            val bounds = coordinates.boundsInWindow()
            registry.update(
                id = id,
                bounds = GazeRect(bounds.left, bounds.top, bounds.right, bounds.bottom),
                enabled = currentEnabled,
                onTriggered = { currentOnTriggered() },
            )
        }
    }
}
