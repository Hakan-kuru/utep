package com.hakankuru.utep_android.features.attendance.data

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

// Yetkili uçlar: AuthedRetrofit ile kullanılır. Yönetici uçlarının yetkisi backend'de ayrıca kontrol edilir.
interface AttendanceApi {

    @GET("me/attendance")
    suspend fun listMine(): List<MyAttendanceDto>

    @POST("attendance/scan")
    suspend fun scan(@Body request: ScanRequest): ScanResultDto

    @GET("events/{eventId}/attendance")
    suspend fun listForEvent(@Path("eventId") eventId: String): List<EventAttendanceDto>

    @GET("events/{eventId}/attendance-qr")
    suspend fun currentQr(@Path("eventId") eventId: String): QrTokenDto

    @PATCH("attendance/{attendanceId}")
    suspend fun update(
        @Path("attendanceId") attendanceId: String,
        @Body request: UpdateAttendanceRequest,
    ): AttendanceUpdateDto
}
