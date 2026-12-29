package com.example.ocula_app.domain.model

enum class GazeCalibrationStatus {
    IN_PROGRESS,
    FINISHED,
    CANCELED,
    FAILED,
}

data class GazeCalibrationRecord(
    val ownerId: String,
    val status: GazeCalibrationStatus,
    val attempt: Int,
    val startedAtMs: Long,
    val endedAtMs: Long?,
    val pointsShown: Int,
    val dataLength: Int,
    val failureReason: String?,
)

/** True jika akun ini punya kalibrasi yang sudah selesai di perangkat ini. */
fun GazeCalibrationRecord?.isCalibratedFor(ownerId: String): Boolean =
    this != null && this.ownerId == ownerId && status == GazeCalibrationStatus.FINISHED
