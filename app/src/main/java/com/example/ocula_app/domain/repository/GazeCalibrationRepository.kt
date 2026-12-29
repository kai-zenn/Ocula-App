package com.example.ocula_app.domain.repository

import com.example.ocula_app.domain.model.GazeCalibrationRecord
import com.example.ocula_app.domain.model.GazeCalibrationStatus
import kotlinx.coroutines.flow.Flow

interface GazeCalibrationRepository {
    fun observe(): Flow<GazeCalibrationRecord?>

    suspend fun read(): GazeCalibrationRecord?

    /** Menulis sesi baru. Nomor percobaan bertambah jika akun yang sama sudah punya record. */
    suspend fun begin(ownerId: String, startedAtMs: Long)

    /** Menutup sesi yang berjalan. Tidak melakukan apa pun jika belum ada sesi. */
    suspend fun end(
        status: GazeCalibrationStatus,
        endedAtMs: Long,
        pointsShown: Int,
        dataLength: Int,
        failureReason: String?,
    )

    /** Menghapus data kalibrasi di perangkat ini. Dipakai saat kalibrasi ulang dimulai. */
    suspend fun reset()

    fun dismissPromptForSession()

    fun isPromptDismissedForSession(): Boolean
}
