package com.hakankuru.utep_android.features.applications.data

import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

// Yetkili uçlar: AuthedRetrofit ile kullanılır.
interface ApplicationsApi {

    @POST("events/{eventId}/applications")
    suspend fun apply(@Path("eventId") eventId: String): ApplicationDto

    @POST("events/{eventId}/application/withdraw")
    suspend fun withdraw(@Path("eventId") eventId: String): ApplicationDto

    @GET("me/applications")
    suspend fun listMine(): List<MyApplicationDto>
}
