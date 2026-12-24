package com.hakankuru.utep_android.features.events.data

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

// Uç giriş yapmamış kullanıcıya da açık; giriş varsa AuthedRetrofit üzerinden kişisel durum da gelir.
interface EventsApi {

    @GET("events")
    suspend fun list(
        @Query("upcoming") upcoming: Boolean? = null,
        @Query("limit") limit: Int? = null,
        @Query("offset") offset: Int? = null,
    ): List<EventDto>

    @GET("events/{eventId}")
    suspend fun detail(@Path("eventId") eventId: String): EventDto
}
