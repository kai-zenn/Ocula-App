package com.example.ocula_app.di

import android.content.Context
import android.util.Log
import com.example.ocula_app.BuildConfig
import com.example.ocula_app.core.gaze.calibration.GazeCalibrator
import com.example.ocula_app.core.gaze.calibration.UnsupportedGazeCalibrator
import com.example.ocula_app.core.network.ApiErrorParser
import com.example.ocula_app.core.network.AuthHeaderInterceptor
import com.example.ocula_app.core.network.NetworkClients
import com.example.ocula_app.core.network.NetworkJson
import com.example.ocula_app.core.network.RequestIdInterceptor
import com.example.ocula_app.core.network.SessionEventSink
import com.example.ocula_app.core.network.TokenAuthenticator
import com.example.ocula_app.core.network.TokenHolder
import com.example.ocula_app.core.gaze.source.EyedidGazeSource
import com.example.ocula_app.core.gaze.source.GazeConfig
import com.example.ocula_app.core.gaze.source.GazeSource
import com.example.ocula_app.core.gaze.source.GazeSourceType
import com.example.ocula_app.core.gaze.source.MockGazeSource
import com.example.ocula_app.data.local.calibration.DataStoreGazeCalibrationRepository
import com.example.ocula_app.data.local.calibration.gazeCalibrationDataStore
import com.example.ocula_app.data.local.session.AndroidKeystoreSessionCrypto
import com.example.ocula_app.data.local.session.EncryptedSessionStore
import com.example.ocula_app.data.local.session.JsonSessionSerializer
import com.example.ocula_app.data.local.session.SessionCrypto
import com.example.ocula_app.data.local.session.SessionSerializer
import com.example.ocula_app.data.local.session.sessionDataStore
import com.example.ocula_app.data.remote.auth.AuthApi
import com.example.ocula_app.data.remote.auth.AuthRefreshApi
import com.example.ocula_app.data.remote.content.MaterialAttachmentApi
import com.example.ocula_app.data.remote.content.StudentContentApi
import com.example.ocula_app.data.remote.content.TeacherContentApi
import com.example.ocula_app.data.remote.progress.StudentProgressApi
import com.example.ocula_app.data.remote.quiz.StudentQuizApi
import com.example.ocula_app.data.remote.quiz.TeacherQuizApi
import com.example.ocula_app.data.remote.space.StudentSpaceApi
import com.example.ocula_app.data.remote.space.TeacherSpaceApi
import com.example.ocula_app.data.repository.AuthRepositoryImpl
import com.example.ocula_app.data.repository.MaterialAttachmentRepositoryImpl
import com.example.ocula_app.data.repository.StudentContentRepositoryImpl
import com.example.ocula_app.data.repository.StudentProgressRepositoryImpl
import com.example.ocula_app.data.repository.StudentQuizRepositoryImpl
import com.example.ocula_app.data.repository.StudentSpaceRepositoryImpl
import com.example.ocula_app.data.repository.TeacherContentRepositoryImpl
import com.example.ocula_app.data.repository.TeacherQuizRepositoryImpl
import com.example.ocula_app.data.repository.TeacherSpaceRepositoryImpl
import com.example.ocula_app.domain.model.SessionState
import com.example.ocula_app.domain.repository.AuthRepository
import com.example.ocula_app.domain.repository.GazeCalibrationRepository
import com.example.ocula_app.domain.repository.MaterialAttachmentRepository
import com.example.ocula_app.domain.repository.SessionStore
import com.example.ocula_app.domain.repository.StudentContentRepository
import com.example.ocula_app.domain.repository.StudentProgressRepository
import com.example.ocula_app.domain.repository.StudentQuizRepository
import com.example.ocula_app.domain.repository.StudentSpaceRepository
import com.example.ocula_app.domain.repository.TeacherContentRepository
import com.example.ocula_app.domain.repository.TeacherQuizRepository
import com.example.ocula_app.domain.repository.TeacherSpaceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.create

class AppContainer(
    context: Context,
    private val baseUrl: String = BuildConfig.API_BASE_URL,
    private val isDebug: Boolean = BuildConfig.DEBUG,
) {
    private val appContext: Context = context.applicationContext

    // 1. Session & Token state
    val sessionCrypto: SessionCrypto by lazy { AndroidKeystoreSessionCrypto() }
    val sessionSerializer: SessionSerializer by lazy { JsonSessionSerializer(NetworkJson) }
    val sessionStore: SessionStore by lazy {
        EncryptedSessionStore(
            dataStore = appContext.sessionDataStore,
            crypto = sessionCrypto,
            serializer = sessionSerializer,
        )
    }
    val tokenHolder: TokenHolder by lazy { TokenHolder() }
    private val sessionStateFlow: MutableStateFlow<SessionState> by lazy {
        MutableStateFlow(SessionState.Restoring)
    }
    private val sessionEventSink: SessionEventSink by lazy {
        object : SessionEventSink {
            override fun emit(state: SessionState) {
                sessionStateFlow.value = state
            }
        }
    }

    // 2. Network helpers
    val requestIdInterceptor: RequestIdInterceptor by lazy { RequestIdInterceptor() }
    val authHeaderInterceptor: AuthHeaderInterceptor by lazy { AuthHeaderInterceptor(tokenHolder) }
    val apiErrorParser: ApiErrorParser by lazy { ApiErrorParser(NetworkJson) }

    // 3. Refresh client (tanpa authenticator & tanpa auth header)
    val refreshClient: OkHttpClient by lazy {
        NetworkClients.createRefreshClient(requestIdInterceptor)
    }
    val refreshRetrofit: Retrofit by lazy {
        NetworkClients.createRetrofit(
            baseUrl = baseUrl,
            client = refreshClient,
            json = NetworkJson,
        )
    }
    val authRefreshApi: AuthRefreshApi by lazy {
        refreshRetrofit.create()
    }

    // 4. TokenAuthenticator & API client utama
    val tokenAuthenticator: TokenAuthenticator by lazy {
        TokenAuthenticator(
            tokens = tokenHolder,
            refreshApi = authRefreshApi,
            sessionStore = sessionStore,
            sessionEvents = sessionEventSink,
            errorParser = apiErrorParser,
            logger = { message ->
                if (isDebug) Log.w("OculaAuth", message)
            },
        )
    }
    val apiClient: OkHttpClient by lazy {
        NetworkClients.createApiClient(
            requestIdInterceptor = requestIdInterceptor,
            authHeaderInterceptor = authHeaderInterceptor,
            isDebug = isDebug,
            authenticator = tokenAuthenticator,
        )
    }
    val apiRetrofit: Retrofit by lazy {
        NetworkClients.createRetrofit(
            baseUrl = baseUrl,
            client = apiClient,
            json = NetworkJson,
        )
    }
    val authApi: AuthApi by lazy {
        apiRetrofit.create()
    }
    val teacherSpaceApi: TeacherSpaceApi by lazy {
        apiRetrofit.create()
    }
    val teacherContentApi: TeacherContentApi by lazy {
        apiRetrofit.create()
    }
    val studentContentApi: StudentContentApi by lazy {
        apiRetrofit.create()
    }
    val teacherQuizApi: TeacherQuizApi by lazy {
        apiRetrofit.create()
    }
    val studentQuizApi: StudentQuizApi by lazy {
        apiRetrofit.create()
    }
    val studentProgressApi: StudentProgressApi by lazy {
        apiRetrofit.create()
    }
    val studentSpaceApi: StudentSpaceApi by lazy {
        apiRetrofit.create()
    }
    val materialAttachmentApi: MaterialAttachmentApi by lazy {
        apiRetrofit.create()
    }

    // 4b. Sumber gaze (pilih di GazeConfig: eyedid atau mock)
    val gazeSource: GazeSource by lazy {
        when (GazeConfig.sourceType) {
            GazeSourceType.EYEDID -> EyedidGazeSource(appContext, GazeConfig.eyedidLicenseKey)
            GazeSourceType.MOCK -> MockGazeSource()
        }
    }

    val gazeCalibrator: GazeCalibrator by lazy {
        (gazeSource as? GazeCalibrator) ?: UnsupportedGazeCalibrator
    }

    val gazeCalibrationRepository: GazeCalibrationRepository by lazy {
        DataStoreGazeCalibrationRepository(appContext.gazeCalibrationDataStore)
    }

    // 5. Repositories
    val authRepository: AuthRepository by lazy {
        AuthRepositoryImpl(
            authApi = authApi,
            sessionStore = sessionStore,
            tokenHolder = tokenHolder,
            tokenAuthenticator = tokenAuthenticator,
            errorParser = apiErrorParser,
            sessionState = sessionStateFlow,
        )
    }
    val teacherSpaceRepository: TeacherSpaceRepository by lazy {
        TeacherSpaceRepositoryImpl(
            spaceApi = teacherSpaceApi,
            errorParser = apiErrorParser,
        )
    }
    val teacherContentRepository: TeacherContentRepository by lazy {
        TeacherContentRepositoryImpl(
            contentApi = teacherContentApi,
            errorParser = apiErrorParser,
        )
    }
    val studentContentRepository: StudentContentRepository by lazy {
        StudentContentRepositoryImpl(
            studentContentApi = studentContentApi,
            errorParser = apiErrorParser,
        )
    }
    val teacherQuizRepository: TeacherQuizRepository by lazy {
        TeacherQuizRepositoryImpl(
            quizApi = teacherQuizApi,
            errorParser = apiErrorParser,
        )
    }
    val studentQuizRepository: StudentQuizRepository by lazy {
        StudentQuizRepositoryImpl(
            quizApi = studentQuizApi,
            errorParser = apiErrorParser,
        )
    }
    val studentProgressRepository: StudentProgressRepository by lazy {
        StudentProgressRepositoryImpl(
            progressApi = studentProgressApi,
            errorParser = apiErrorParser,
        )
    }
    val studentSpaceRepository: StudentSpaceRepository by lazy {
        StudentSpaceRepositoryImpl(
            studentSpaceApi = studentSpaceApi,
            errorParser = apiErrorParser,
        )
    }
    val materialAttachmentRepository: MaterialAttachmentRepository by lazy {
        MaterialAttachmentRepositoryImpl(
            attachmentApi = materialAttachmentApi,
            errorParser = apiErrorParser,
        )
    }
}
