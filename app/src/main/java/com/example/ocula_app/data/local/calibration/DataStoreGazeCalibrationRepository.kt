package com.example.ocula_app.data.local.calibration

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ocula_app.domain.model.GazeCalibrationRecord
import com.example.ocula_app.domain.model.GazeCalibrationStatus
import com.example.ocula_app.domain.repository.GazeCalibrationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

val Context.gazeCalibrationDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "ocula_gaze_calibration",
)

class DataStoreGazeCalibrationRepository(
    private val dataStore: DataStore<Preferences>,
) : GazeCalibrationRepository {

    @Volatile private var promptDismissed = false

    override fun observe(): Flow<GazeCalibrationRecord?> =
        dataStore.data.map { it.toRecord() }

    override suspend fun read(): GazeCalibrationRecord? =
        dataStore.data.first().toRecord()

    override suspend fun begin(ownerId: String, startedAtMs: Long) {
        dataStore.edit { prefs ->
            val previous = prefs.toRecord()
            val attempt = if (previous?.ownerId == ownerId) previous.attempt + 1 else 1
            prefs[KEY_OWNER_ID] = ownerId
            prefs[KEY_STATUS] = GazeCalibrationStatus.IN_PROGRESS.name
            prefs[KEY_ATTEMPT] = attempt
            prefs[KEY_STARTED_AT] = startedAtMs
            prefs.remove(KEY_ENDED_AT)
            prefs[KEY_POINTS_SHOWN] = 0
            prefs[KEY_DATA_LENGTH] = -1
            prefs.remove(KEY_FAILURE_REASON)
        }
    }

    override suspend fun end(
        status: GazeCalibrationStatus,
        endedAtMs: Long,
        pointsShown: Int,
        dataLength: Int,
        failureReason: String?,
    ) {
        dataStore.edit { prefs ->
            if (prefs[KEY_OWNER_ID] == null) return@edit
            prefs[KEY_STATUS] = status.name
            prefs[KEY_ENDED_AT] = endedAtMs
            prefs[KEY_POINTS_SHOWN] = pointsShown
            prefs[KEY_DATA_LENGTH] = dataLength
            if (failureReason == null) {
                prefs.remove(KEY_FAILURE_REASON)
            } else {
                prefs[KEY_FAILURE_REASON] = failureReason
            }
        }
    }

    override suspend fun reset() {
        dataStore.edit { it.clear() }
    }

    override fun dismissPromptForSession() {
        promptDismissed = true
    }

    override fun isPromptDismissedForSession(): Boolean = promptDismissed

    private fun Preferences.toRecord(): GazeCalibrationRecord? {
        val ownerId = this[KEY_OWNER_ID] ?: return null
        val status = this[KEY_STATUS]
            ?.let { raw -> runCatching { GazeCalibrationStatus.valueOf(raw) }.getOrNull() }
            ?: GazeCalibrationStatus.FAILED
        return GazeCalibrationRecord(
            ownerId = ownerId,
            status = status,
            attempt = this[KEY_ATTEMPT] ?: 1,
            startedAtMs = this[KEY_STARTED_AT] ?: 0L,
            endedAtMs = this[KEY_ENDED_AT],
            pointsShown = this[KEY_POINTS_SHOWN] ?: 0,
            dataLength = this[KEY_DATA_LENGTH] ?: -1,
            failureReason = this[KEY_FAILURE_REASON],
        )
    }

    private companion object {
        val KEY_OWNER_ID = stringPreferencesKey("owner_id")
        val KEY_STATUS = stringPreferencesKey("status")
        val KEY_ATTEMPT = intPreferencesKey("attempt")
        val KEY_STARTED_AT = longPreferencesKey("started_at_ms")
        val KEY_ENDED_AT = longPreferencesKey("ended_at_ms")
        val KEY_POINTS_SHOWN = intPreferencesKey("points_shown")
        val KEY_DATA_LENGTH = intPreferencesKey("data_length")
        val KEY_FAILURE_REASON = stringPreferencesKey("failure_reason")
    }
}
