package com.example.ocula_app.core.network

import android.util.Log
import java.util.concurrent.TimeUnit
import kotlinx.serialization.json.Json
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Response
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

class DebugHttpLoggingInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val startNs = System.nanoTime()
        val response = chain.proceed(request)
        val tookMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startNs)

        val requestId = response.header(RequestIdInterceptor.HEADER_REQUEST_ID)
            ?: request.header(RequestIdInterceptor.HEADER_REQUEST_ID)
            ?: "-"
        val hasAuth = request.header(AuthHeaderInterceptor.HEADER_AUTHORIZATION) != null
        val authMarker = if (hasAuth) " [Authorization: <redacted>]" else ""

        Log.d(
            TAG,
            "${request.method} ${request.url.encodedPath} -> ${response.code} (${tookMs}ms) reqId=$requestId$authMarker",
        )
        return response
    }

    private companion object {
        const val TAG = "OculaHttp"
    }
}

object NetworkClients {
    private const val CONNECT_TIMEOUT_SECONDS = 10L
    private const val READ_TIMEOUT_SECONDS = 20L
    private const val WRITE_TIMEOUT_SECONDS = 20L
    private const val CALL_TIMEOUT_SECONDS = 30L
    private val JSON_MEDIA_TYPE = "application/json; charset=UTF-8".toMediaType()

    fun createRefreshClient(
        requestIdInterceptor: RequestIdInterceptor,
    ): OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(CONNECT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .readTimeout(READ_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .writeTimeout(WRITE_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .callTimeout(CALL_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .addInterceptor(requestIdInterceptor)
        .build()

    fun createApiClient(
        requestIdInterceptor: RequestIdInterceptor,
        authHeaderInterceptor: AuthHeaderInterceptor,
        isDebug: Boolean,
        authenticator: Authenticator? = null,
    ): OkHttpClient {
        val builder = OkHttpClient.Builder()
            .connectTimeout(CONNECT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(READ_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .writeTimeout(WRITE_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .callTimeout(CALL_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .addInterceptor(requestIdInterceptor)
            .addInterceptor(authHeaderInterceptor)

        if (isDebug) {
            builder.addInterceptor(DebugHttpLoggingInterceptor())
        }
        if (authenticator != null) {
            builder.authenticator(authenticator)
        }
        return builder.build()
    }

    fun createRetrofit(
        baseUrl: String,
        client: OkHttpClient,
        json: Json = NetworkJson,
    ): Retrofit {
        require(baseUrl.endsWith("/")) { "API baseUrl wajib diakhiri '/'" }
        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(json.asConverterFactory(JSON_MEDIA_TYPE))
            .build()
    }
}