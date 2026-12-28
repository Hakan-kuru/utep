package com.hakankuru.utep_android.features.attendance.data

import retrofit2.http.GET

// Yetkili uç: AuthedRetrofit ile kullanılır.
interface AttendanceApi {

    @GET("me/attendance")
    suspend fun listMine(): List<MyAttendanceDto>
}
