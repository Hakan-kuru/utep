package com.hakankuru.utep_android.features.applications.data

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

// Yalnızca kulüp yöneticisi kullanır; uç yetkisi backend'de ayrıca kontrol edilir (AuthedRetrofit).
interface ManagerApplicationsApi {

    @GET("events/{eventId}/applications")
    suspend fun forEvent(@Path("eventId") eventId: String): List<ManagerApplicationDto>

    @POST("applications/{applicationId}/accept")
    suspend fun accept(@Path("applicationId") applicationId: String): ApplicationDto

    @POST("applications/{applicationId}/reject")
    suspend fun reject(
        @Path("applicationId") applicationId: String,
        @Body body: RejectApplicationRequest,
    ): ApplicationDto

    @POST("applications/{applicationId}/waitlist")
    suspend fun waitlist(@Path("applicationId") applicationId: String): ApplicationDto
}
