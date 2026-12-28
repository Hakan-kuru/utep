package com.hakankuru.utep_android.features.attendance.data

import com.hakankuru.utep_android.features.events.data.MyAttendanceStatusDto
import kotlinx.serialization.Serializable

// Backend: GET /me/attendance. Her kayıt bir başvuruya ve o başvurunun etkinliğine bağlıdır.
@Serializable
data class MyAttendanceDto(
    val id: String,
    // Yoklama henüz alınmadıysa null.
    val status: MyAttendanceStatusDto? = null,
    val application: AttendedApplicationDto,
)

@Serializable
data class AttendedApplicationDto(
    val id: String,
    val event: AttendedEventDto,
)

@Serializable
data class AttendedEventDto(
    val id: String,
    val name: String,
    val startAt: String,
    val endAt: String,
)
