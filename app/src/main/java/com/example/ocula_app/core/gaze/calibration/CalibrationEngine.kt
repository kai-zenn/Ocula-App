package com.example.ocula_app.core.gaze.calibration

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class CalibrationPhase {
    IDLE,
    WAITING_FIRST_POINT,
    HOLDING,
    COLLECTING,
    FINISHED,
    CANCELED,
    START_FAILED,
}

enum class CameraFault {
    CAMERA_START,
    CAMERA_INTERRUPT,
    UNKNOWN,
}

data class CalibrationPoint(
    val number: Int,
    val x: Float,
    val y: Float,
    val colorIndex: Int,
)

data class CalibrationSnapshot(
    val phase: CalibrationPhase = CalibrationPhase.IDLE,
    val point: CalibrationPoint? = null,
    val progress: Float = 0f,
    val pointsShown: Int = 0,
    val dataLength: Int = -1,
    val cameraFault: CameraFault? = null,
)

/**
 * Urutan kalibrasi mengikuti MainActivity pada sample Eyedid.
 * - Titik pertama: teks 2,5 detik, lalu titik muncul dan langsung mengumpulkan sampel.
 * - Titik berikutnya: titik muncul, diam 1,2 detik, lalu mengumpulkan sampel.
 * - Progress hanya diterima saat mengumpulkan sampel.
 * - Warna memakai palet sample: nomor titik 1 jatuh di indeks 1 (Ungu), modulo 7.
 * - Nomor titik direset setiap kalibrasi dimulai (sample tidak mereset).
 */
class CalibrationEngine(
    private val scope: CoroutineScope,
    private val collectSamples: () -> Unit,
) {
    private val _state = MutableStateFlow(CalibrationSnapshot())
    val state: StateFlow<CalibrationSnapshot> = _state.asStateFlow()

    private var job: Job? = null
    private var awaitingFirstPoint = false
    private var pointNumber = 0

    @Synchronized
    fun begin(accepted: Boolean) {
        cancelJob()
        pointNumber = 0
        awaitingFirstPoint = accepted
        _state.value = CalibrationSnapshot(
            phase = if (accepted) CalibrationPhase.WAITING_FIRST_POINT else CalibrationPhase.START_FAILED,
        )
    }

    @Synchronized
    fun onNextPoint(x: Float, y: Float) {
        if (!isCalibrating()) return
        val isFirst = awaitingFirstPoint
        awaitingFirstPoint = false
        pointNumber += 1
        val point = CalibrationPoint(
            number = pointNumber,
            x = x,
            y = y,
            colorIndex = pointNumber % PALETTE_SIZE,
        )
        cancelJob()
        job = scope.launch {
            if (isFirst) {
                delay(FIRST_POINT_TEXT_MS)
                showPoint(point, collecting = true)
                collectSamples()
            } else {
                showPoint(point, collecting = false)
                delay(NEXT_POINT_HOLD_MS)
                markCollecting()
                collectSamples()
            }
        }
    }

    @Synchronized
    fun onProgress(progress: Float) {
        if (_state.value.phase != CalibrationPhase.COLLECTING) return
        _state.update { it.copy(progress = progress.coerceIn(0f, 1f)) }
    }

    @Synchronized
    fun onFinished(dataLength: Int) {
        if (!isCalibrating()) return
        cancelJob()
        awaitingFirstPoint = false
        _state.update { it.copy(phase = CalibrationPhase.FINISHED, dataLength = dataLength) }
    }

    @Synchronized
    fun onCanceled(dataLength: Int) {
        if (!isCalibrating()) return
        cancelJob()
        awaitingFirstPoint = false
        _state.update { it.copy(phase = CalibrationPhase.CANCELED, dataLength = dataLength) }
    }

    @Synchronized
    fun onTrackingStarted() {
        _state.update { it.copy(cameraFault = null) }
    }

    @Synchronized
    fun onTrackingStopped(fault: CameraFault?) {
        if (isCalibrating()) {
            cancelJob()
            awaitingFirstPoint = false
            _state.update { it.copy(phase = CalibrationPhase.CANCELED) }
        }
        if (fault != null) {
            _state.update { it.copy(cameraFault = fault) }
        }
    }

    @Synchronized
    fun reset() {
        cancelJob()
        awaitingFirstPoint = false
        pointNumber = 0
        _state.value = CalibrationSnapshot()
    }

    private fun showPoint(point: CalibrationPoint, collecting: Boolean) {
        _state.update {
            it.copy(
                phase = if (collecting) CalibrationPhase.COLLECTING else CalibrationPhase.HOLDING,
                point = point,
                progress = 0f,
                pointsShown = point.number,
            )
        }
    }

    private fun markCollecting() {
        _state.update {
            if (it.phase == CalibrationPhase.HOLDING) it.copy(phase = CalibrationPhase.COLLECTING) else it
        }
    }

    private fun isCalibrating(): Boolean = when (_state.value.phase) {
        CalibrationPhase.WAITING_FIRST_POINT,
        CalibrationPhase.HOLDING,
        CalibrationPhase.COLLECTING -> true
        else -> false
    }

    private fun cancelJob() {
        job?.cancel()
        job = null
    }

    private companion object {
        const val FIRST_POINT_TEXT_MS = 2_500L
        const val NEXT_POINT_HOLD_MS = 1_200L
        const val PALETTE_SIZE = 7
    }
}
