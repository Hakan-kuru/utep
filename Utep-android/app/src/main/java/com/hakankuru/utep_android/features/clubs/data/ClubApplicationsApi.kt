package com.hakankuru.utep_android.features.clubs.data

import retrofit2.http.Body
import retrofit2.http.POST

// Yetkili uç: AuthedRetrofit ile kullanılır. Başvuru PENDING olarak kaydedilir; kulüp admin onayında açılır.
interface ClubApplicationsApi {

    @POST("club-applications")
    suspend fun apply(@Body request: CreateClubApplicationRequest): ClubApplicationDto
}
