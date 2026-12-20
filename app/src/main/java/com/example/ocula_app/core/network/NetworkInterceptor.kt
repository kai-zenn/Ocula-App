package com.example.ocula_app.core.network

import java.util.UUID
import okhttp3.Interceptor
import okhttp3.Response
import retrofit2.Invocation

class RequestIdInterceptor : Interceptor {
    @Volatile
    var lastRequestId: String? = null
        private set

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val requestId = original.header(HEADER_REQUEST_ID) ?: UUID.randomUUID().toString()
        val request = if (original.header(HEADER_REQUEST_ID) == null) {
            original.newBuilder()
                .header(HEADER_REQUEST_ID, requestId)
                .build()
        } else {
            original
        }

        val response = chain.proceed(request)
        lastRequestId = response.header(HEADER_REQUEST_ID) ?: requestId
        return response
    }

    companion object {
        const val HEADER_REQUEST_ID = "X-Request-ID"
    }
}

class AuthHeaderInterceptor(
    private val tokenHolder: TokenHolder,
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val isAuthenticated = original
            .tag(Invocation::class.java)
            ?.method()
            ?.isAnnotationPresent(Authenticated::class.java) == true

        val token = tokenHolder.accessToken?.value
        val request = if (isAuthenticated && !token.isNullOrBlank()) {
            original.newBuilder()
                .header(HEADER_AUTHORIZATION, "Bearer $token")
                .build()
        } else {
            original
        }

        return chain.proceed(request)
    }

    companion object {
        const val HEADER_AUTHORIZATION = "Authorization"
    }
}