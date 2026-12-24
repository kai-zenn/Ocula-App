package com.example.ocula_app.core.gaze.model

/**
 * Representasi titik koordinat pandangan mata dalam satuan piksel layar.
 */
data class GazePoint(
    val x: Float,
    val y: Float
) {
    companion object {
        val Zero = GazePoint(0f, 0f)
    }
}

/**
 * Representasi batas persegi (rectangle) murni Kotlin untuk target dwell selection.
 */
data class GazeRect(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float
) {
    val width: Float get() = right - left
    val height: Float get() = bottom - top
}

/**
 * Status pelacakan pandangan mata dari GazeSource.
 */
enum class GazeStatus {
    IDLE,
    TRACKING,
    FACE_NOT_FOUND,
    EYE_CLOSED,
    CALIBRATING,
    OFFSCREEN,
    ERROR
}

/**
 * Sampel data gaze yang dipancarkan oleh GazeSource.
 */
data class GazeSample(
    val point: GazePoint,
    val timestampMs: Long = System.currentTimeMillis(),
    val status: GazeStatus = GazeStatus.TRACKING,
    val isBlinking: Boolean = false,
    val fixationScore: Float = 0f
) {
    val isValidTracking: Boolean
        get() = status == GazeStatus.TRACKING && !isBlinking
}

/**
 * Target interaksi yang dapat dipilih menggunakan dwell selection.
 */
data class DwellTarget(
    val id: String,
    val bounds: GazeRect,
    val minDwellTimeMs: Long = 1000L
) {
    /**
     * Mengecek apakah koordinat gaze berada di dalam batas area target,
     * dengan margin toleransi opsional (misalnya hysteresis).
     */
    fun contains(point: GazePoint, marginPx: Float = 0f): Boolean {
        return point.x >= bounds.left - marginPx &&
                point.x <= bounds.right + marginPx &&
                point.y >= bounds.top - marginPx &&
                point.y <= bounds.bottom + marginPx
    }
}

/**
 * Status kondisi Dwell Selection.
 */
sealed interface DwellState {
    data object Idle : DwellState

    data class Targeting(
        val targetId: String,
        val elapsedMs: Long,
        val progress: Float
    ) : DwellState

    data class Triggered(
        val targetId: String
    ) : DwellState
}
