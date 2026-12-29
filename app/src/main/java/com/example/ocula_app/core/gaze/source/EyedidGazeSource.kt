package com.example.ocula_app.core.gaze.source

import android.content.Context
import android.util.Log
import camp.visual.eyedid.gazetracker.GazeTracker
import camp.visual.eyedid.gazetracker.callback.CalibrationCallback
import camp.visual.eyedid.gazetracker.callback.InitializationCallback
import camp.visual.eyedid.gazetracker.callback.StatusCallback
import camp.visual.eyedid.gazetracker.callback.TrackingCallback
import camp.visual.eyedid.gazetracker.constant.CalibrationModeType
import camp.visual.eyedid.gazetracker.constant.GazeTrackerOptions
import camp.visual.eyedid.gazetracker.constant.StatusErrorType
import camp.visual.eyedid.gazetracker.metrics.BlinkInfo
import camp.visual.eyedid.gazetracker.metrics.FaceInfo
import camp.visual.eyedid.gazetracker.metrics.GazeInfo
import camp.visual.eyedid.gazetracker.metrics.UserStatusInfo
import camp.visual.eyedid.gazetracker.metrics.state.TrackingState
import com.example.ocula_app.core.gaze.calibration.CalibrationEngine
import com.example.ocula_app.core.gaze.calibration.CalibrationSnapshot
import com.example.ocula_app.core.gaze.calibration.CameraFault
import com.example.ocula_app.core.gaze.calibration.GazeCalibrator
import com.example.ocula_app.core.gaze.model.GazePoint
import com.example.ocula_app.core.gaze.model.GazeSample
import com.example.ocula_app.core.gaze.model.GazeStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * GazeSource berbasis Eyedid SDK (kamera depan, pemrosesan di device).
 *
 * Pemakaian: izin kamera harus sudah diberikan sebelum [start] dipanggil
 * (lihat GazeInputHost). Tanpa license key, [start] hanya mengatur status ERROR.
 */
class EyedidGazeSource(
    context: Context,
    private val licenseKey: String,
) : GazeSource, GazeCalibrator {

    private val appContext = context.applicationContext

    @Volatile private var gazeTracker: GazeTracker? = null
    @Volatile private var initializing = false
    @Volatile private var wantTracking = false

    private val calibrationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val calibrationEngine = CalibrationEngine(
        scope = calibrationScope,
        collectSamples = { gazeTracker?.startCollectSamples() },
    )

    private val _gazeFlow = MutableStateFlow(
        GazeSample(point = GazePoint.Zero, status = GazeStatus.IDLE)
    )
    override val gazeFlow: StateFlow<GazeSample> = _gazeFlow.asStateFlow()

    private val _status = MutableStateFlow(GazeStatus.IDLE)
    override val status: StateFlow<GazeStatus> = _status.asStateFlow()

    private val _trackingRunning = MutableStateFlow(false)
    override val trackingRunning: StateFlow<Boolean> = _trackingRunning.asStateFlow()

    override val calibration: StateFlow<CalibrationSnapshot> = calibrationEngine.state

    override val supported: Boolean = true

    override fun start() {
        wantTracking = true

        if (licenseKey.isBlank()) {
            Log.e(TAG, "EYEDID_LICENSE_KEY kosong di local.properties")
            _status.value = GazeStatus.ERROR
            return
        }

        val tracker = gazeTracker
        if (tracker != null) {
            tracker.startTracking()
            return
        }
        if (initializing) return

        initializing = true
        GazeTracker.initGazeTracker(
            appContext,
            licenseKey,
            InitializationCallback { created, error ->
                initializing = false
                if (created == null) {
                    Log.e(TAG, "Inisialisasi Eyedid gagal: $error")
                    _status.value = GazeStatus.ERROR
                    return@InitializationCallback
                }
                created.setTrackingCallback(trackingCallback)
                created.setStatusCallback(statusCallback)
                created.setCalibrationCallback(calibrationCallback)
                gazeTracker = created
                if (wantTracking) created.startTracking()
            },
            GazeTrackerOptions.Builder().build(),
        )
    }

    override fun stop() {
        wantTracking = false
        gazeTracker?.stopTracking()
        _trackingRunning.value = false
        calibrationEngine.onTrackingStopped(fault = null)
        _gazeFlow.value = _gazeFlow.value.copy(status = GazeStatus.IDLE)
        _status.value = GazeStatus.IDLE
    }

    override fun startCalibration(): Boolean {
        val tracker = gazeTracker
        val accepted = _trackingRunning.value && tracker != null && runCatching {
            tracker.startCalibration(CalibrationModeType.DEFAULT)
        }.getOrElse { error ->
            Log.e(TAG, "Memulai kalibrasi Eyedid gagal", error)
            false
        }
        calibrationEngine.begin(accepted)
        return accepted
    }

    override fun resetCalibration() {
        calibrationEngine.reset()
    }

    override fun restartTracking() {
        start()
    }

    private val trackingCallback = object : TrackingCallback {
        override fun onMetrics(
            timestamp: Long,
            gazeInfo: GazeInfo,
            faceInfo: FaceInfo,
            blinkInfo: BlinkInfo,
            userStatusInfo: UserStatusInfo,
        ) {
            // Blink belum dipetakan: BlinkInfo belum diverifikasi di device, jadi isBlinking tetap false.
            val newStatus = if (gazeInfo.trackingState == TrackingState.SUCCESS) {
                GazeStatus.TRACKING
            } else {
                GazeStatus.OFFSCREEN
            }
            _status.value = newStatus
            _gazeFlow.value = GazeSample(
                point = GazePoint(gazeInfo.x.toFloat(), gazeInfo.y.toFloat()),
                timestampMs = System.currentTimeMillis(),
                status = newStatus,
            )
        }

        override fun onDrop(timestamp: Long) {
            Log.d(TAG, "frame drop $timestamp")
        }
    }

    private val statusCallback = object : StatusCallback {
        override fun onStarted() {
            _trackingRunning.value = true
            calibrationEngine.onTrackingStarted()
            _status.value = GazeStatus.TRACKING
        }

        override fun onStopped(error: StatusErrorType?) {
            _trackingRunning.value = false
            val fault = error?.takeIf { it != StatusErrorType.ERROR_NONE }?.toCameraFault()
            calibrationEngine.onTrackingStopped(fault)
            if (fault != null) {
                Log.e(TAG, "Kamera berhenti dengan error: $error")
                _status.value = GazeStatus.ERROR
            } else {
                _status.value = GazeStatus.IDLE
            }
        }
    }

    private val calibrationCallback = object : CalibrationCallback {
        override fun onCalibrationProgress(progress: Float) {
            calibrationEngine.onProgress(progress)
        }

        override fun onCalibrationNextPoint(x: Float, y: Float) {
            calibrationEngine.onNextPoint(x, y)
        }

        override fun onCalibrationFinished(calibrationData: DoubleArray?) {
            calibrationEngine.onFinished(calibrationData?.size ?: -1)
        }

        override fun onCalibrationCanceled(calibrationData: DoubleArray?) {
            calibrationEngine.onCanceled(calibrationData?.size ?: -1)
        }
    }

    private companion object {
        const val TAG = "EyedidGazeSource"
    }
}

private fun StatusErrorType.toCameraFault(): CameraFault = when (this) {
    StatusErrorType.ERROR_CAMERA_START -> CameraFault.CAMERA_START
    StatusErrorType.ERROR_CAMERA_INTERRUPT -> CameraFault.CAMERA_INTERRUPT
    else -> CameraFault.UNKNOWN
}
