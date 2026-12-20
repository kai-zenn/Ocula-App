package com.example.ocula_app.di

import android.content.Context
import com.example.ocula_app.BuildConfig
import com.example.ocula_app.core.network.ApiErrorParser
import com.example.ocula_app.core.network.AuthHeaderInterceptor
import com.example.ocula_app.core.network.NetworkClients
import com.example.ocula_app.core.network.NetworkJson
import com.example.ocula_app.core.network.RequestIdInterceptor
import com.example.ocula_app.core.network.TokenHolder
import okhttp3.OkHttpClient
import retrofit2.Retrofit

class AppContainer(
    context: Context,
    private val baseUrl: String = BuildConfig.API_BASE_URL,
    private val isDebug: Boolean = BuildConfig.DEBUG,
) {
    private val appContext: Context = context.applicationContext

    val tokenHolder: TokenHolder by lazy { TokenHolder() }

    val requestIdInterceptor: RequestIdInterceptor by lazy { RequestIdInterceptor() }
    val authHeaderInterceptor: AuthHeaderInterceptor by lazy { AuthHeaderInterceptor(tokenHolder) }
    val apiErrorParser: ApiErrorParser by lazy { ApiErrorParser(NetworkJson) }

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

    val apiClient: OkHttpClient by lazy {
        NetworkClients.createApiClient(
            requestIdInterceptor = requestIdInterceptor,
            authHeaderInterceptor = authHeaderInterceptor,
            isDebug = isDebug,
            authenticator = null,
        )
    }
    val apiRetrofit: Retrofit by lazy {
        NetworkClients.createRetrofit(
            baseUrl = baseUrl,
            client = apiClient,
            json = NetworkJson,
        )
    }
}