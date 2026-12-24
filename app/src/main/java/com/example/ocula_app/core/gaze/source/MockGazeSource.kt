package com.example.ocula_app.core.gaze.source

import com.example.ocula_app.core.gaze.model.GazePoint
import com.example.ocula_app.core.gaze.model.GazeSample
import com.example.ocula_app.core.gaze.model.GazeStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Implementasi mock GazeSource untuk keperluan testing dan Compose Preview tanpa hardware/SDK.
 */
class MockGazeSource(
    private val scope: CoroutineScope = CoroutineScope(Dispatchers.Default)
) : GazeSource {

    private val _gazeFlow = MutableStateFlow(
        GazeSample(point = GazePoint.Zero, status = GazeStatus.IDLE)
    )
    override val gazeFlow: StateFlow<GazeSample> = _gazeFlow.asStateFlow()

    private val _status = MutableStateFlow(GazeStatus.IDLE)
    override val status: StateFlow<GazeStatus> = _status.asStateFlow()

    private var simulationJob: Job? = null

    override fun start() {
        _status.value = GazeStatus.TRACKING
        _gazeFlow.value = GazeSample(
            point = GazePoint(500f, 500f),
            status = GazeStatus.TRACKING
        )
    }

    override fun stop() {
        simulationJob?.cancel()
        simulationJob = null
        _status.value = GazeStatus.IDLE
        _gazeFlow.value = _gazeFlow.value.copy(status = GazeStatus.IDLE)
    }

    /**
     * Mengirimkan sampel gaze secara manual (bermanfaat untuk pengujian unit & integrasi).
     */
    fun emitSample(sample: GazeSample) {
        _status.value = sample.status
        _gazeFlow.value = sample
    }

    /**
     * Memunculkan simulasi pergerakan gaze dari titik asal ke titik target secara halus.
     */
    fun simulateMovement(
        from: GazePoint,
        to: GazePoint,
        durationMs: Long = 1000L,
        stepIntervalMs: Long = 16L,
        onComplete: (() -> Unit)? = null
    ) {
        simulationJob?.cancel()
        simulationJob = scope.launch {
            _status.value = GazeStatus.TRACKING
            val steps = (durationMs / stepIntervalMs).toInt().coerceAtLeast(1)
            val dx = (to.x - from.x) / steps
            val dy = (to.y - from.y) / steps

            var currentX = from.x
            var currentY = from.y

            for (stepIndex in 0..steps) {
                val sample = GazeSample(
                    point = GazePoint(currentX, currentY),
                    timestampMs = System.currentTimeMillis(),
                    status = GazeStatus.TRACKING
                )
                _gazeFlow.value = sample
                currentX += dx
                currentY += dy
                delay(stepIntervalMs)
            }

            _gazeFlow.value = GazeSample(
                point = to,
                timestampMs = System.currentTimeMillis(),
                status = GazeStatus.TRACKING
            )
            onComplete?.invoke()
        }
    }

    /**
     * Mensimulasikan kondisi kedipan mata selama durasi tertentu.
     */
    fun simulateBlink(durationMs: Long = 200L, onComplete: (() -> Unit)? = null) {
        simulationJob?.cancel()
        simulationJob = scope.launch {
            val lastPoint = _gazeFlow.value.point
            _gazeFlow.value = GazeSample(
                point = lastPoint,
                status = GazeStatus.TRACKING,
                isBlinking = true
            )
            delay(durationMs)
            _gazeFlow.value = GazeSample(
                point = lastPoint,
                status = GazeStatus.TRACKING,
                isBlinking = false
            )
            onComplete?.invoke()
        }
    }
}
