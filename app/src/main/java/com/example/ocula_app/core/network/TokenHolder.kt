package com.example.ocula_app.core.network

data class AccessToken(
    val value: String,
    val expiresAtEpochMs: Long,
)

class TokenHolder {
    @Volatile
    var accessToken: AccessToken? = null

    @Volatile
    var refreshToken: String? = null

    fun clear() {
        accessToken = null
        refreshToken = null
    }
}