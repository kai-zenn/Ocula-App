package com.example.ocula_app.core.gaze.source

import com.example.ocula_app.BuildConfig

/**
 * Sumber gaze yang dipakai aplikasi. Atur lewat gradle property `-PGAZE_SOURCE=mock`
 * untuk memakai mock (tanpa kamera). Default: eyedid.
 */
enum class GazeSourceType { EYEDID, MOCK }

object GazeConfig {
    val sourceType: GazeSourceType = when (BuildConfig.GAZE_SOURCE.lowercase()) {
        "mock" -> GazeSourceType.MOCK
        else -> GazeSourceType.EYEDID
    }

    /** Diisi dari local.properties (EYEDID_LICENSE_KEY). Kosong berarti belum dikonfigurasi. */
    val eyedidLicenseKey: String = BuildConfig.EYEDID_LICENSE_KEY
}
