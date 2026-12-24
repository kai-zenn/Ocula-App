package com.example.ocula_app.core.gaze.dwell

import com.example.ocula_app.core.gaze.model.DwellState
import com.example.ocula_app.core.gaze.model.DwellTarget
import com.example.ocula_app.core.gaze.model.GazeSample

/**
 * Detektor Dwell Selection murni Kotlin (tidak terikat SDK/UI).
 * Mengatur deteksi target, pencatatan timer, toleransi hysteresis,
 * penanganan kedipan (blink grace period), dan pencegahan pemicuan berulang (debounce).
 */
class DwellDetector(
    var config: DwellDetectorConfig = DwellDetectorConfig()
) {
    private var currentTargetId: String? = null
    private var dwellStartTimeMs: Long = 0L
    private var accumulatedPauseMs: Long = 0L
    private var pauseStartTimeMs: Long? = null

    private var lastTriggeredTargetId: String? = null
    private var lastTriggeredTimeMs: Long = 0L

    /**
     * Memproses sampel gaze baru dan mengembalikan status [DwellState] terkini.
     *
     * @param sample Sampel gaze terbaru.
     * @param targets Daftar target interaksi yang aktif di layar.
     */
    fun processSample(sample: GazeSample, targets: List<DwellTarget>): DwellState {
        val now = sample.timestampMs

        // 1. Cek Cooldown setelah Trigger
        lastTriggeredTargetId?.let { targetId ->
            if (now - lastTriggeredTimeMs < config.repeatCooldownMs) {
                return DwellState.Triggered(targetId)
            } else {
                lastTriggeredTargetId = null
            }
        }

        // 2. Cek Validitas Pelacakan (Tracking & Kedipan)
        if (!sample.isValidTracking) {
            val activeId = currentTargetId ?: return DwellState.Idle

            val pauseStart = pauseStartTimeMs ?: run {
                pauseStartTimeMs = now
                now
            }

            val pauseDuration = now - pauseStart
            if (pauseDuration > config.blinkGracePeriodMs) {
                resetDwellTracking()
                return DwellState.Idle
            }

            // Selama grace period, timer ditahan pada progress terakhir
            val effectiveElapsed = (pauseStart - dwellStartTimeMs) - accumulatedPauseMs
            val currentTarget = targets.firstOrNull { it.id == activeId }
            val requiredTime = currentTarget?.minDwellTimeMs ?: config.dwellDurationMs
            val progress = (effectiveElapsed.toFloat() / requiredTime.toFloat()).coerceIn(0f, 1f)

            return DwellState.Targeting(
                targetId = activeId,
                elapsedMs = effectiveElapsed.coerceAtLeast(0L),
                progress = progress
            )
        }

        // Jika kembali valid dari jeda/kedipan singkat
        pauseStartTimeMs?.let { pauseStart ->
            accumulatedPauseMs += (now - pauseStart)
            pauseStartTimeMs = null
        }

        // 3. Evaluasi Target
        var activeTarget: DwellTarget? = null

        // Utamakan target saat ini menggunakan margin Hysteresis
        if (currentTargetId != null) {
            val current = targets.firstOrNull { it.id == currentTargetId }
            if (current != null && current.contains(sample.point, marginPx = config.hysteresisMarginPx)) {
                activeTarget = current
            }
        }

        // Jika tidak ada di target saat ini (atau belum ada target), cari di semua target tanpa margin
        if (activeTarget == null) {
            activeTarget = targets.firstOrNull { it.contains(sample.point, marginPx = 0f) }
        }

        // 4. Update State berdasarkan Target Aktif
        if (activeTarget != null) {
            if (activeTarget.id != currentTargetId) {
                // Berpindah target
                currentTargetId = activeTarget.id
                dwellStartTimeMs = now
                accumulatedPauseMs = 0L
                pauseStartTimeMs = null
            }

            val totalElapsed = (now - dwellStartTimeMs) - accumulatedPauseMs
            val requiredTime = activeTarget.minDwellTimeMs.takeIf { it > 0 } ?: config.dwellDurationMs
            val progress = (totalElapsed.toFloat() / requiredTime.toFloat()).coerceIn(0f, 1f)

            return if (progress >= 1.0f) {
                lastTriggeredTargetId = activeTarget.id
                lastTriggeredTimeMs = now
                resetDwellTracking()
                DwellState.Triggered(activeTarget.id)
            } else {
                DwellState.Targeting(
                    targetId = activeTarget.id,
                    elapsedMs = totalElapsed.coerceAtLeast(0L),
                    progress = progress
                )
            }
        } else {
            // Tatapan di luar semua target
            resetDwellTracking()
            return DwellState.Idle
        }
    }

    /**
     * Mereset pelacakan dwell internal.
     */
    fun reset() {
        resetDwellTracking()
        lastTriggeredTargetId = null
        lastTriggeredTimeMs = 0L
    }

    private fun resetDwellTracking() {
        currentTargetId = null
        dwellStartTimeMs = 0L
        accumulatedPauseMs = 0L
        pauseStartTimeMs = null
    }
}
