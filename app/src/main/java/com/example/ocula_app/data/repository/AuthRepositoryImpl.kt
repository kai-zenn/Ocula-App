package com.example.ocula_app.data.repository

import com.example.ocula_app.core.common.AppError
import com.example.ocula_app.core.common.AppResult
import com.example.ocula_app.core.network.ApiEnvelope
import com.example.ocula_app.core.network.ApiErrorParser
import com.example.ocula_app.core.network.RefreshOutcome
import com.example.ocula_app.core.network.TokenAuthenticator
import com.example.ocula_app.core.network.TokenHolder
import com.example.ocula_app.data.remote.auth.AuthApi
import com.example.ocula_app.data.remote.auth.AuthResponseDto
import com.example.ocula_app.data.remote.auth.LogoutRequestDto
import com.example.ocula_app.data.remote.auth.RegisterStudentRequestDto
import com.example.ocula_app.data.remote.auth.RegisterTeacherRequestDto
import com.example.ocula_app.data.remote.auth.StudentLoginRequestDto
import com.example.ocula_app.data.remote.auth.TeacherLoginRequestDto
import com.example.ocula_app.data.remote.auth.toAuthSession
import com.example.ocula_app.data.remote.auth.toDomain
import com.example.ocula_app.domain.model.AuthUser
import com.example.ocula_app.domain.model.SessionState
import com.example.ocula_app.domain.model.SignOutReason
import com.example.ocula_app.domain.repository.AuthRepository
import com.example.ocula_app.domain.repository.SessionStore
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import retrofit2.Response

class AuthRepositoryImpl(
    private val authApi: AuthApi,
    private val sessionStore: SessionStore,
    private val tokenHolder: TokenHolder,
    private val tokenAuthenticator: TokenAuthenticator,
    private val errorParser: ApiErrorParser,
    private val sessionState: MutableStateFlow<SessionState>,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val nowProvider: () -> Long = { System.currentTimeMillis() },
) : AuthRepository {

    override fun observeSession(): Flow<SessionState> = sessionState.asStateFlow()

    override suspend fun restore(): AppResult<AuthUser?> = withContext(ioDispatcher) {
        sessionState.value = SessionState.Restoring

        val stored = try {
            sessionStore.read()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            tokenHolder.clear()
            sessionState.value = SessionState.SignedOut(SignOutReason.NONE)
            return@withContext AppResult.Failure(AppError.Unexpected)
        }

        if (stored == null) {
            tokenHolder.clear()
            sessionState.value = SessionState.SignedOut(SignOutReason.NONE)
            return@withContext AppResult.Success(null)
        }

        when (val outcome = tokenAuthenticator.refreshWithStoredSession(stored)) {
            is RefreshOutcome.Success -> AppResult.Success(outcome.user)
            is RefreshOutcome.Rejected, RefreshOutcome.NoSession -> AppResult.Success(null)
            is RefreshOutcome.Unreachable -> AppResult.Failure(outcome.error)
        }
    }

    override suspend fun loginTeacher(
        email: String,
        password: String,
    ): AppResult<AuthUser> = executeAuth {
        authApi.loginTeacher(TeacherLoginRequestDto(email = email, password = password))
    }

    override suspend fun loginStudent(
        studentCode: String,
        pin: String,
    ): AppResult<AuthUser> = executeAuth {
        authApi.loginStudent(StudentLoginRequestDto(studentCode = studentCode, pin = pin))
    }

    override suspend fun registerTeacher(
        displayName: String,
        email: String,
        password: String,
    ): AppResult<AuthUser> = executeAuth {
        authApi.registerTeacher(
            RegisterTeacherRequestDto(
                displayName = displayName,
                email = email,
                password = password,
            ),
        )
    }

    override suspend fun registerStudent(
        displayName: String,
        studentCode: String,
        pin: String,
    ): AppResult<AuthUser> = executeAuth {
        authApi.registerStudent(
            RegisterStudentRequestDto(
                displayName = displayName,
                studentCode = studentCode,
                pin = pin,
            ),
        )
    }

    override suspend fun logout(): AppResult<Unit> = withContext(ioDispatcher) {
        val refreshToken = tokenHolder.refreshToken ?: try {
            sessionStore.read()?.refreshToken
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }

        try {
            if (refreshToken.isNullOrBlank()) {
                AppResult.Success(Unit)
            } else {
                val response = withTimeout(LOGOUT_TIMEOUT_MS) {
                    authApi.logout(LogoutRequestDto(refreshToken = refreshToken))
                }
                if (response.isSuccessful) {
                    AppResult.Success(Unit)
                } else {
                    AppResult.Failure(errorParser.fromResponse(response))
                }
            }
        } catch (_: TimeoutCancellationException) {
            AppResult.Failure(AppError.Timeout)
        } catch (t: Throwable) {
            AppResult.Failure(errorParser.fromThrowable(t))
        } finally {
            withContext(NonCancellable) {
                clearLocalSession(SignOutReason.LOGGED_OUT)
            }
        }
    }

    override suspend fun currentUser(): AppResult<AuthUser> = withContext(ioDispatcher) {
        val response = try {
            authApi.me()
        } catch (t: Throwable) {
            return@withContext AppResult.Failure(errorParser.fromThrowable(t))
        }

        if (!response.isSuccessful) {
            val error = errorParser.fromResponse(response)
            if (error is AppError.Api) {
                when {
                    error.httpStatus == 403 && error.code == "ACCOUNT_SUSPENDED" -> {
                        clearLocalSession(SignOutReason.ACCOUNT_SUSPENDED)
                    }
                    error.httpStatus == 401 && error.code == "TOKEN_REVOKED" -> {
                        clearLocalSession(SignOutReason.SESSION_REVOKED)
                    }
                    error.httpStatus == 401 &&
                            (error.code == "TOKEN_EXPIRED" || error.code == "UNAUTHENTICATED") -> {
                        clearLocalSession(SignOutReason.SESSION_EXPIRED)
                    }
                }
            }
            return@withContext AppResult.Failure(error)
        }

        val user = response.body()?.data?.user?.toDomain()
            ?: return@withContext AppResult.Failure(AppError.Unexpected)

        AppResult.Success(user)
    }

    private suspend fun executeAuth(
        apiCall: suspend () -> Response<ApiEnvelope<AuthResponseDto>>,
    ): AppResult<AuthUser> = withContext(ioDispatcher) {
        val response = try {
            apiCall()
        } catch (t: Throwable) {
            return@withContext AppResult.Failure(errorParser.fromThrowable(t))
        }

        if (!response.isSuccessful) {
            return@withContext AppResult.Failure(errorParser.fromResponse(response))
        }

        val dto = response.body()?.data
            ?: return@withContext AppResult.Failure(AppError.Unexpected)
        val mapped = dto.toAuthSession(nowProvider())
            ?: return@withContext AppResult.Failure(AppError.Unexpected)

        try {
            sessionStore.write(mapped.storedSession)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            return@withContext AppResult.Failure(AppError.Unexpected)
        }

        tokenHolder.accessToken = mapped.accessToken
        tokenHolder.refreshToken = mapped.storedSession.refreshToken
        sessionState.value = SessionState.SignedIn(mapped.user)
        AppResult.Success(mapped.user)
    }

    private suspend fun clearLocalSession(reason: SignOutReason) {
        tokenHolder.clear()
        try {
            sessionStore.clear()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Tetap lanjut emit SignedOut agar user tidak terjebak di state aktif
        }
        sessionState.value = SessionState.SignedOut(reason)
    }

    private companion object {
        const val LOGOUT_TIMEOUT_MS = 5_000L
    }
}