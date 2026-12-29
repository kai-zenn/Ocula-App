package com.example.ocula_app.core.gaze.calibration

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Kontrak kalibrasi. Hanya sumber yang didukung SDK (Eyedid) yang mengimplementasikannya. */
interface GazeCalibrator {
    val supported: Boolean
    val trackingRunning: StateFlow<Boolean>
    val calibration: StateFlow<CalibrationSnapshot>

    /** Mengembalikan true jika SDK menerima permintaan kalibrasi. */
    fun startCalibration(): Boolean

    fun resetCalibration()

    fun restartTracking()
}

/** Dipakai saat sumber gaze tidak mendukung kalibrasi, misalnya mode mock. */
object UnsupportedGazeCalibrator : GazeCalibrator {
    override val supported: Boolean = false
    override val trackingRunning: StateFlow<Boolean> = MutableStateFlow(false).asStateFlow()
    override val calibration: StateFlow<CalibrationSnapshot> =
        MutableStateFlow(CalibrationSnapshot()).asStateFlow()

    override fun startCalibration(): Boolean = false

    override fun resetCalibration() = Unit

    override fun restartTracking() = Unit
}
