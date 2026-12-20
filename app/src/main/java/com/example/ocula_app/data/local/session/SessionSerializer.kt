package com.example.ocula_app.data.local.session

import com.example.ocula_app.core.network.NetworkJson
import com.example.ocula_app.domain.model.AuthUser
import com.example.ocula_app.domain.model.Role
import com.example.ocula_app.domain.model.StoredSession
import com.example.ocula_app.domain.model.UserId
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

interface SessionSerializer {
    fun toBytes(session: StoredSession): ByteArray
    fun fromBytes(bytes: ByteArray): StoredSession
}

class JsonSessionSerializer(
    private val json: Json = NetworkJson,
) : SessionSerializer {

    override fun toBytes(session: StoredSession): ByteArray {
        val payload = PersistedSession(
            userId = session.user.id.value,
            displayName = session.user.displayName,
            email = session.user.email,
            role = session.user.role.name,
            refreshToken = session.refreshToken,
            refreshTokenExpiresAtEpochMs = session.refreshTokenExpiresAtEpochMs,
        )
        return json.encodeToString(PersistedSession.serializer(), payload)
            .toByteArray(Charsets.UTF_8)
    }

    override fun fromBytes(bytes: ByteArray): StoredSession {
        val payload = json.decodeFromString(
            PersistedSession.serializer(),
            bytes.toString(Charsets.UTF_8),
        )
        require(payload.userId.isNotBlank()) { "userId tidak boleh kosong" }
        require(payload.displayName.isNotBlank()) { "displayName tidak boleh kosong" }
        require(payload.refreshToken.isNotBlank()) { "refreshToken tidak boleh kosong" }

        val role = when (payload.role) {
            Role.TEACHER.name -> Role.TEACHER
            Role.STUDENT.name -> Role.STUDENT
            else -> throw IllegalArgumentException("Role tidak dikenal")
        }

        return StoredSession(
            user = AuthUser(
                id = UserId(payload.userId),
                displayName = payload.displayName,
                email = payload.email,
                role = role,
            ),
            refreshToken = payload.refreshToken,
            refreshTokenExpiresAtEpochMs = payload.refreshTokenExpiresAtEpochMs,
        )
    }

    @Serializable
    private data class PersistedSession(
        val userId: String,
        val displayName: String,
        val email: String? = null,
        val role: String,
        val refreshToken: String,
        val refreshTokenExpiresAtEpochMs: Long,
    )
}