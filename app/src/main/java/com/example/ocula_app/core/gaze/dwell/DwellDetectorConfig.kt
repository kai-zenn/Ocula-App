package com.example.ocula_app.core.gaze.dwell

/**
 * Konfigurasi parameter interaksi Dwell Selection.
 * Semua nilai bersifat configurable agar mudah disesuaikan dengan hasil pengujian perangkat.
 *
 * @property dwellDurationMs Durasi pandangan bertahan pada target sebelum aksi terpicu.
 * @property hysteresisMarginPx Toleransi tambahan area target (px) saat dwell sedang berjalan untuk mencegah jitter.
 * @property blinkGracePeriodMs Toleransi kedipan singkat (ms) sebelum timer dwell direset.
 * @property repeatCooldownMs Jeda (ms) setelah aksi terpicu agar tidak memicu pemilihan berulang (debounce).
 */
data class DwellDetectorConfig(
    val dwellDurationMs: Long = 1000L,
    val hysteresisMarginPx: Float = 24f,
    val blinkGracePeriodMs: Long = 350L,
    val repeatCooldownMs: Long = 500L
)
