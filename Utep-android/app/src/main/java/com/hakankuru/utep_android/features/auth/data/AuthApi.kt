package com.hakankuru.utep_android.features.auth.data

import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): AuthResponse

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): AuthResponse

    // Senkron: OkHttp Authenticator'ı arka plan iş parçacığında bloklayarak çağırır.
    @POST("auth/refresh")
    fun refresh(@Body request: RefreshRequest): Call<AuthTokensDto>

    @POST("auth/logout")
    suspend fun logout(@Body request: RefreshRequest): Response<ResponseBody>

    @POST("auth/password/forgot")
    suspend fun forgotPassword(@Body request: ForgotPasswordRequest): Response<ResponseBody>

    @POST("auth/password/reset")
    suspend fun resetPassword(@Body request: ResetPasswordRequest): Response<ResponseBody>
}
