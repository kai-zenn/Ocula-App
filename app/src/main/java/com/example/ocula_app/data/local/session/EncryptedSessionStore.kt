package com.example.ocula_app.data.local.session

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ocula_app.domain.model.StoredSession
import com.example.ocula_app.domain.repository.SessionStore
import java.util.Base64
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.first

const val SESSION_DATASTORE_NAME = "ocula_session"

val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(
    name = SESSION_DATASTORE_NAME,
)

class EncryptedSessionStore(
    private val dataStore: DataStore<Preferences>,
    private val crypto: SessionCrypto,
    private val serializer: SessionSerializer,
) : SessionStore {

    override suspend fun read(): StoredSession? {
        val encoded = dataStore.data.first()[SESSION_BLOB_KEY] ?: return null
        return try {
            val blob = decodeBlob(encoded)
            val plaintext = crypto.decrypt(blob)
            serializer.fromBytes(plaintext)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            clear()
            null
        }
    }

    override suspend fun write(session: StoredSession) {
        val plaintext = serializer.toBytes(session)
        val blob = crypto.encrypt(plaintext)
        val encoded = encodeBlob(blob)
        dataStore.edit { prefs ->
            prefs[SESSION_BLOB_KEY] = encoded
        }
    }

    override suspend fun clear() {
        dataStore.edit { prefs ->
            prefs.remove(SESSION_BLOB_KEY)
        }
    }

    private fun encodeBlob(blob: EncryptedBlob): String {
        require(blob.iv.size in 1..MAX_IV_BYTES) { "Panjang IV tidak valid" }
        val combined = ByteArray(1 + blob.iv.size + blob.ciphertext.size)
        combined[0] = blob.iv.size.toByte()
        blob.iv.copyInto(combined, destinationOffset = 1)
        blob.ciphertext.copyInto(combined, destinationOffset = 1 + blob.iv.size)
        return Base64.getEncoder().encodeToString(combined)
    }

    private fun decodeBlob(encoded: String): EncryptedBlob {
        val combined = Base64.getDecoder().decode(encoded)
        require(combined.size >= 2) { "Blob terlalu pendek" }
        val ivLength = combined[0].toInt() and 0xFF
        require(ivLength in 1..MAX_IV_BYTES && combined.size > 1 + ivLength) {
            "Struktur blob tidak valid"
        }
        val iv = combined.copyOfRange(1, 1 + ivLength)
        val ciphertext = combined.copyOfRange(1 + ivLength, combined.size)
        return EncryptedBlob(iv = iv, ciphertext = ciphertext)
    }

    private companion object {
        val SESSION_BLOB_KEY = stringPreferencesKey("session_blob")
        const val MAX_IV_BYTES = 255
    }
}