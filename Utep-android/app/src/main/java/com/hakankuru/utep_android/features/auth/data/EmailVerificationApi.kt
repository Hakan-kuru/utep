package com.hakankuru.utep_android.features.auth.data

import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

// Yetkili uçlar: AuthedRetrofit ile kullanılır. Backend: /auth/email/verification/*
interface EmailVerificationApi {

    @POST("auth/email/verification/request")
    suspend fun request(): Response<ResponseBody>

    @POST("auth/email/verification/confirm")
    suspend fun confirm(@Body request: VerifyEmailRequest): UserDto
}
