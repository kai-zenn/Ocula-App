package com.example.ocula_app.domain.model

@JvmInline
value class UserId(val value: String)

enum class Role {
    TEACHER,
    STUDENT,
}

data class AuthUser(
    val id: UserId,
    val displayName: String,
    val email: String?,
    val role: Role,
)

data class StoredSession(
    val user: AuthUser,
    val refreshToken: String,
    val refreshTokenExpiresAtEpochMs: Long,
)

enum class SignOutReason {
    NONE,
    LOGGED_OUT,
    SESSION_EXPIRED,
    SESSION_REVOKED,
    ACCOUNT_SUSPENDED,
}

sealed interface SessionState {
    data object Restoring : SessionState
    data class SignedOut(val reason: SignOutReason) : SessionState
    data class SignedIn(val user: AuthUser) : SessionState
    data class Unreachable(val cached: StoredSession?) : SessionState
}