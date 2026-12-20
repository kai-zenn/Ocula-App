package com.example.ocula_app.data.remote.auth

import com.example.ocula_app.core.network.AccessToken
import com.example.ocula_app.domain.model.AuthUser
import com.example.ocula_app.domain.model.Role
import com.example.ocula_app.domain.model.StoredSession
import com.example.ocula_app.domain.model.UserId

data class MappedAuthSession(
    val user: AuthUser,
    val accessToken: AccessToken,
    val storedSession: StoredSession,
)

fun AuthUserDto.toDomain(): AuthUser? {
    if (id.isBlank() || displayName.isBlank()) return null

    val mappedRole = when (role) {
        "teacher" -> Role.TEACHER
        "student" -> Role.STUDENT
        else -> return null
    }

    return AuthUser(
        id = UserId(id),
        displayName = displayName,
        email = email,
        role = mappedRole,
    )
}

fun AuthResponseDto.toAuthSession(nowEpochMs: Long): MappedAuthSession? {
    if (accessToken.isBlank() || refreshToken.isBlank()) return null
    if (accessTokenExpiresIn <= 0L || refreshTokenExpiresIn <= 0L) return null

    val mappedUser = user.toDomain() ?: return null
    val accessExpiryMs = nowEpochMs + (accessTokenExpiresIn * 1000L)
    val refreshExpiryMs = nowEpochMs + (refreshTokenExpiresIn * 1000L)

    return MappedAuthSession(
        user = mappedUser,
        accessToken = AccessToken(
            value = accessToken,
            expiresAtEpochMs = accessExpiryMs,
        ),
        storedSession = StoredSession(
            user = mappedUser,
            refreshToken = refreshToken,
            refreshTokenExpiresAtEpochMs = refreshExpiryMs,
        ),
    )
}