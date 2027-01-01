package com.hakankuru.utep_android.features.clubs.data

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

// Yetkili uçlar: AuthedRetrofit ile kullanılır. Yetki kontrolü backend'de ayrıca yapılır.
interface PresidencyApi {

    @POST("clubs/{clubId}/presidency-transfers")
    suspend fun request(
        @Path("clubId") clubId: String,
        @Body request: CreatePresidencyTransferRequest,
    ): PresidencyTransferDto

    @GET("clubs/{clubId}/presidency-transfers")
    suspend fun listForClub(@Path("clubId") clubId: String): List<PresidencyTransferDto>

    @POST("presidency-transfers/{transferId}/cancel")
    suspend fun cancel(@Path("transferId") transferId: String): PresidencyTransferDto
}
