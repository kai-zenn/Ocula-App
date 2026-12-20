package com.example.ocula_app.data.remote.auth

import com.example.ocula_app.core.network.ApiEnvelope
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthRefreshApi {
    @POST("api/v1/auth/refresh")
    fun refreshCall(
        @Body body: RefreshRequestDto,
    ): Call<ApiEnvelope<AuthResponseDto>>
}