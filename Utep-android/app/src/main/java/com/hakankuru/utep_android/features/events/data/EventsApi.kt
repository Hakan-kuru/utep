package com.hakankuru.utep_android.features.events.data

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

// Liste ve detay uçları giriş yapmamış kullanıcıya da açık; giriş varsa AuthedRetrofit üzerinden kişisel durum da gelir.
// Oluşturma, iptal ve silme yalnızca kulübün yöneticisine açıktır (AuthedRetrofit).
interface EventsApi {

    @GET("events")
    suspend fun list(
        @Query("upcoming") upcoming: Boolean? = null,
        @Query("limit") limit: Int? = null,
        @Query("offset") offset: Int? = null,
    ): List<EventDto>

    @GET("events")
    suspend fun listForClub(
        @Query("clubId") clubId: String,
        @Query("limit") limit: Int? = null,
    ): List<EventDto>

    @GET("events/{eventId}")
    suspend fun detail(@Path("eventId") eventId: String): EventDto

    @POST("clubs/{clubId}/events")
    suspend fun create(
        @Path("clubId") clubId: String,
        @Body request: CreateEventRequest,
    ): EventDto

    @PATCH("events/{eventId}")
    suspend fun update(
        @Path("eventId") eventId: String,
        @Body request: UpdateEventRequest,
    ): EventDto

    @POST("events/{eventId}/cancel")
    suspend fun cancel(@Path("eventId") eventId: String): EventDto

    // Yanıt gövdesi yok (204).
    @DELETE("events/{eventId}")
    suspend fun delete(@Path("eventId") eventId: String)
}
