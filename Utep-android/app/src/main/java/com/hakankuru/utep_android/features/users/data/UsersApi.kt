package com.hakankuru.utep_android.features.users.data

import com.hakankuru.utep_android.features.auth.data.UserDto
import retrofit2.http.GET

// Backend: src/users/users.controller.ts (yetkili, Bearer token gerekir)
interface UsersApi {

    @GET("users/me")
    suspend fun me(): UserDto
}
