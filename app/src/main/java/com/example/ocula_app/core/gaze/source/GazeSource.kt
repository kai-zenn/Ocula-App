package com.example.ocula_app.core.gaze.source

import com.example.ocula_app.core.gaze.model.GazeSample
import com.example.ocula_app.core.gaze.model.GazeStatus
import kotlinx.coroutines.flow.StateFlow

/**
 * Kontrak abstraksi sumber data gaze (gaze stream).
 * Memisahkan logika aplikasi dari implementasi SDK spesifik (misal Eyedid SDK atau Mock).
 */
interface GazeSource {
    /**
     * Aliran data sampel gaze terbaru.
     */
    val gazeFlow: StateFlow<GazeSample>

    /**
     * Status pelacakan gaze saat ini.
     */
    val status: StateFlow<GazeStatus>

    /**
     * Memulai pemancaran data gaze.
     */
    fun start()

    /**
     * Menghentikan pemancaran data gaze.
     */
    fun stop()
}
