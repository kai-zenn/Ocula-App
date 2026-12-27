package com.example.ocula_app.core.gaze.source

import android.content.Context
import android.util.Log
import camp.visual.eyedid.gazetracker.GazeTracker
import camp.visual.eyedid.gazetracker.callback.InitializationCallback
import camp.visual.eyedid.gazetracker.callback.StatusCallback
import camp.visual.eyedid.gazetracker.callback.TrackingCallback
import camp.visual.eyedid.gazetracker.constant.GazeTrackerOptions
import camp.visual.eyedid.gazetracker.constant.StatusErrorType
import camp.visual.eyedid.gazetracker.metrics.BlinkInfo
import camp.visual.eyedid.gazetracker.metrics.FaceInfo
import camp.visual.eyedid.gazetracker.metrics.GazeInfo
import camp.visual.eyedid.gazetracker.metrics.UserStatusInfo
import camp.visual.eyedid.gazetracker.metrics.state.TrackingState
import com.example.ocula_app.core.gaze.model.GazePoint
import com.example.ocula_app.core.gaze.model.GazeSample
import com.example.ocula_app.core.gaze.model.GazeStatus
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
) : GazeSource {

    private val appContext = context.applicationContext

    private val _gazeFlow = MutableStateFlow(
        GazeSample(point = GazePoint.Zero, status = GazeStatus.IDLE)
    )
    override val gazeFlow: StateFlow<GazeSample> = _gazeFlow.asStateFlow()

    private val _status = MutableStateFlow(GazeStatus.IDLE)
    override val status: StateFlow<GazeStatus> = _status.asStateFlow()

    @Volatile private var gazeTracker: GazeTracker? = null
    @Volatile private var initializing = false
    @Volatile private var wantTracking = false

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
                gazeTracker = created
                if (wantTracking) created.startTracking()
            },
            GazeTrackerOptions.Builder().build(),
        )
    }

    override fun stop() {
        wantTracking = false
        gazeTracker?.stopTracking()
        _gazeFlow.value = _gazeFlow.value.copy(status = GazeStatus.IDLE)
        _status.value = GazeStatus.IDLE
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
            _status.value = GazeStatus.TRACKING
        }

        override fun onStopped(error: StatusErrorType) {
            if (error != StatusErrorType.ERROR_NONE) {
                Log.e(TAG, "Kamera berhenti dengan error: $error")
                _status.value = GazeStatus.ERROR
            } else {
                _status.value = GazeStatus.IDLE
            }
        }
    }

    private companion object {
        const val TAG = "EyedidGazeSource"
    }
}
