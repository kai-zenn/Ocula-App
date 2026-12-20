package com.example.ocula_app.core.network

import com.example.ocula_app.core.common.AppError
import com.example.ocula_app.data.remote.auth.AuthRefreshApi
import com.example.ocula_app.data.remote.auth.RefreshRequestDto
import com.example.ocula_app.data.remote.auth.toAuthSession
import com.example.ocula_app.domain.model.AuthUser
import com.example.ocula_app.domain.model.SessionState
import com.example.ocula_app.domain.model.SignOutReason
import com.example.ocula_app.domain.model.StoredSession
import com.example.ocula_app.domain.repository.SessionStore
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route

interface SessionEventSink {
    fun emit(state: SessionState)
}

sealed interface RefreshOutcome {
    data class Success(
        val user: AuthUser,
        val accessToken: AccessToken,
        val session: StoredSession,
    ) : RefreshOutcome

    data class Rejected(val reason: SignOutReason) : RefreshOutcome
    data class Unreachable(val error: AppError) : RefreshOutcome
    data object NoSession : RefreshOutcome
}

class TokenAuthenticator(
    private val tokens: TokenHolder,
    private val refreshApi: AuthRefreshApi,
    private val sessionStore: SessionStore,
    private val sessionEvents: SessionEventSink,
    private val errorParser: ApiErrorParser = ApiErrorParser(NetworkJson),
    private val nowProvider: () -> Long = { System.currentTimeMillis() },
    private val logger: (String) -> Unit = {},
) : Authenticator {

    private val refreshLock = Any()

    override fun authenticate(route: Route?, response: Response): Request? {
        val failedAuthHeader = response.request.header(AuthHeaderInterceptor.HEADER_AUTHORIZATION)
        if (failedAuthHeader.isNullOrBlank() || response.priorResponse != null) {
            return null
        }

        val failedBearer = failedAuthHeader.removePrefix("Bearer ").trim()

        return synchronized(refreshLock) {
            val currentAccess = tokens.accessToken?.value
            if (!currentAccess.isNullOrBlank() && currentAccess != failedBearer) {
                return@synchronized response.request.newBuilder()
                    .header(AuthHeaderInterceptor.HEADER_AUTHORIZATION, "Bearer $currentAccess")
                    .build()
            }

            val refreshToken = tokens.refreshToken
            if (refreshToken.isNullOrBlank()) {
                clearLocalSession()
                sessionEvents.emit(SessionState.SignedOut(SignOutReason.SESSION_EXPIRED))
                return@synchronized null
            }

            when (val outcome = refreshInternal(refreshToken, cachedForUnreachable = null)) {
                is RefreshOutcome.Success -> response.request.newBuilder()
                    .header(
                        AuthHeaderInterceptor.HEADER_AUTHORIZATION,
                        "Bearer ${outcome.accessToken.value}",
                    )
                    .build()

                else -> null
            }
        }
    }

    fun refreshWithStoredSession(stored: StoredSession): RefreshOutcome {
        return synchronized(refreshLock) {
            val activeRefreshToken = tokens.refreshToken?.takeIf { it.isNotBlank() }
                ?: stored.refreshToken
            if (activeRefreshToken.isBlank()) {
                clearLocalSession()
                sessionEvents.emit(SessionState.SignedOut(SignOutReason.SESSION_EXPIRED))
                return@synchronized RefreshOutcome.NoSession
            }

            refreshInternal(activeRefreshToken, cachedForUnreachable = stored)
        }
    }

    private fun refreshInternal(
        refreshToken: String,
        cachedForUnreachable: StoredSession?,
    ): RefreshOutcome {
        val httpResponse = try {
            refreshApi.refreshCall(RefreshRequestDto(refreshToken)).execute()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val error = errorParser.fromThrowable(e)
            logger("REFRESH_CASE=R-4 error=${error::class.simpleName}")
            sessionEvents.emit(SessionState.Unreachable(cachedForUnreachable))
            return RefreshOutcome.Unreachable(error)
        }

        if (httpResponse.isSuccessful) {
            val dto = httpResponse.body()?.data
            val mapped = dto?.toAuthSession(nowProvider())
            if (mapped == null) {
                logger("REFRESH_CASE=PARSE_ERROR status=${httpResponse.code()}")
                sessionEvents.emit(SessionState.Unreachable(cachedForUnreachable))
                return RefreshOutcome.Unreachable(AppError.Unexpected)
            }

            try {
                runBlocking { sessionStore.write(mapped.storedSession) }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                logger("REFRESH_CASE=R-3 PERSIST_FAILED")
                return RefreshOutcome.Unreachable(AppError.Unexpected)
            }

            tokens.accessToken = mapped.accessToken
            tokens.refreshToken = mapped.storedSession.refreshToken
            sessionEvents.emit(SessionState.SignedIn(mapped.user))
            return RefreshOutcome.Success(
                user = mapped.user,
                accessToken = mapped.accessToken,
                session = mapped.storedSession,
            )
        }

        val error = errorParser.fromResponse(httpResponse)
        if (error is AppError.Api) {
            val rejectionReason = when {
                error.httpStatus == 401 && error.code == "TOKEN_EXPIRED" -> SignOutReason.SESSION_EXPIRED
                error.httpStatus == 401 && error.code == "TOKEN_REVOKED" -> SignOutReason.SESSION_REVOKED
                error.httpStatus == 401 && error.code == "UNAUTHENTICATED" -> SignOutReason.SESSION_EXPIRED
                error.httpStatus == 403 && error.code == "ACCOUNT_SUSPENDED" -> SignOutReason.ACCOUNT_SUSPENDED
                else -> null
            }

            if (rejectionReason != null) {
                clearLocalSession()
                logger("REFRESH_REJECTED code=${error.code} reqId=${error.requestId ?: "-"}")
                sessionEvents.emit(SessionState.SignedOut(rejectionReason))
                return RefreshOutcome.Rejected(rejectionReason)
            }

            logger("REFRESH_TRANSIENT status=${error.httpStatus} code=${error.code} reqId=${error.requestId ?: "-"}")
        } else {
            logger("REFRESH_TRANSIENT error=${error::class.simpleName}")
        }

        sessionEvents.emit(SessionState.Unreachable(cachedForUnreachable))
        return RefreshOutcome.Unreachable(error)
    }

    private fun clearLocalSession() {
        tokens.clear()
        try {
            runBlocking { sessionStore.clear() }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            logger("SESSION_CLEAR_FAILED")
        }
    }
}