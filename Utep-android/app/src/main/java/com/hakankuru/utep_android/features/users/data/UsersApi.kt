package com.hakankuru.utep_android.features.users.data

import com.hakankuru.utep_android.features.auth.data.CreateProfileRequest
import com.hakankuru.utep_android.features.auth.data.UserDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

// Backend: src/users/users.controller.ts. Her iki uç da Firebase ID token ister.
interface UsersApi {

    @GET("users/me")
    suspend fun me(): UserDto

    @POST("users/me")
    suspend fun createProfile(@Body request: CreateProfileRequest): UserDto
}
