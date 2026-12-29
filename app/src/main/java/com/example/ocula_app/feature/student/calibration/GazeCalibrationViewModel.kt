package com.example.ocula_app.feature.student.calibration

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ocula_app.core.gaze.calibration.CalibrationPhase
import com.example.ocula_app.core.gaze.calibration.CalibrationPoint
import com.example.ocula_app.core.gaze.calibration.CalibrationSnapshot
import com.example.ocula_app.core.gaze.calibration.CameraFault
import com.example.ocula_app.core.gaze.calibration.GazeCalibrator
import com.example.ocula_app.domain.model.GazeCalibrationStatus
import com.example.ocula_app.domain.repository.GazeCalibrationRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface GazeCalibrationUiState {
    data object Unsupported : GazeCalibrationUiState
    data object PreparingCamera : GazeCalibrationUiState
    data object Ready : GazeCalibrationUiState
    data class CameraFailed(val fault: CameraFault) : GazeCalibrationUiState
    data object WaitingFirstPoint : GazeCalibrationUiState
    data class ShowingPoint(
        val point: CalibrationPoint,
        val collecting: Boolean,
        val progress: Float,
    ) : GazeCalibrationUiState
    data class Finished(val dataLength: Int) : GazeCalibrationUiState
    data object Canceled : GazeCalibrationUiState
    data object StartFailed : GazeCalibrationUiState
}

internal fun mapCalibrationUiState(
    supported: Boolean,
    trackingRunning: Boolean,
    snapshot: CalibrationSnapshot,
): GazeCalibrationUiState {
    if (!supported) return GazeCalibrationUiState.Unsupported
    if (snapshot.phase == CalibrationPhase.FINISHED) {
        return GazeCalibrationUiState.Finished(snapshot.dataLength)
    }
    snapshot.cameraFault?.let { return GazeCalibrationUiState.CameraFailed(it) }
    return when (snapshot.phase) {
        CalibrationPhase.CANCELED -> GazeCalibrationUiState.Canceled
        CalibrationPhase.START_FAILED -> GazeCalibrationUiState.StartFailed
        CalibrationPhase.WAITING_FIRST_POINT -> GazeCalibrationUiState.WaitingFirstPoint
        CalibrationPhase.HOLDING, CalibrationPhase.COLLECTING -> {
            val point = snapshot.point
            if (point == null) {
                GazeCalibrationUiState.Ready
            } else {
                GazeCalibrationUiState.ShowingPoint(
                    point = point,
                    collecting = snapshot.phase == CalibrationPhase.COLLECTING,
                    progress = snapshot.progress,
                )
            }
        }
        CalibrationPhase.IDLE, CalibrationPhase.FINISHED ->
            if (trackingRunning) GazeCalibrationUiState.Ready else GazeCalibrationUiState.PreparingCamera
    }
}

class GazeCalibrationViewModel(
    private val calibrator: GazeCalibrator,
    private val repository: GazeCalibrationRepository,
    private val ownerId: String,
    private val recalibrate: Boolean,
    private val nowMs: () -> Long = System::currentTimeMillis,
) : ViewModel() {

    private var sessionActive = false

    val state: StateFlow<GazeCalibrationUiState> = combine(
        calibrator.trackingRunning,
        calibrator.calibration,
    ) { running, snapshot ->
        mapCalibrationUiState(calibrator.supported, running, snapshot)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = mapCalibrationUiState(
            calibrator.supported,
            calibrator.trackingRunning.value,
            calibrator.calibration.value,
        ),
    )

    init {
        viewModelScope.launch {
            calibrator.calibration
                .distinctUntilChanged()
                .collect { snapshot -> persistTransition(snapshot) }
        }
    }

    fun onStartClicked() {
        if (state.value != GazeCalibrationUiState.Ready) return
        viewModelScope.launch {
            if (recalibrate) repository.reset()
            sessionActive = true
            repository.begin(ownerId, nowMs())
            calibrator.startCalibration()
        }
    }

    fun onRetryClicked() {
        calibrator.resetCalibration()
        if (!calibrator.trackingRunning.value) calibrator.restartTracking()
    }

    fun onCancelClicked() {
        viewModelScope.launch {
            if (!sessionActive) return@launch
            sessionActive = false
            val snapshot = calibrator.calibration.value
            repository.end(
                status = GazeCalibrationStatus.CANCELED,
                endedAtMs = nowMs(),
                pointsShown = snapshot.pointsShown,
                dataLength = snapshot.dataLength,
                failureReason = "USER_CANCELED",
            )
        }
    }

    fun onSkipClicked() {
        if (!recalibrate) repository.dismissPromptForSession()
    }

    private suspend fun persistTransition(snapshot: CalibrationSnapshot) {
        if (!sessionActive) return
        when (snapshot.phase) {
            CalibrationPhase.FINISHED -> close(
                GazeCalibrationStatus.FINISHED,
                snapshot,
                reason = null,
            )
            CalibrationPhase.CANCELED -> close(
                GazeCalibrationStatus.CANCELED,
                snapshot,
                reason = snapshot.cameraFault?.name ?: "CANCELED",
            )
            CalibrationPhase.START_FAILED -> close(
                GazeCalibrationStatus.FAILED,
                snapshot,
                reason = "START_FAILED",
            )
            else -> Unit
        }
    }

    private suspend fun close(
        status: GazeCalibrationStatus,
        snapshot: CalibrationSnapshot,
        reason: String?,
    ) {
        sessionActive = false
        repository.end(
            status = status,
            endedAtMs = nowMs(),
            pointsShown = snapshot.pointsShown,
            dataLength = snapshot.dataLength,
            failureReason = reason,
        )
    }
}

class GazeCalibrationViewModelFactory(
    private val calibrator: GazeCalibrator,
    private val repository: GazeCalibrationRepository,
    private val ownerId: String,
    private val recalibrate: Boolean,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
        GazeCalibrationViewModel(calibrator, repository, ownerId, recalibrate) as T
}
