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

// POST /attendance/scan: öğrencinin QR okutması. Aynı öğrenci tekrar okutursa alreadyRecorded true olur.
@Serializable
data class ScanRequest(val token: String)

@Serializable
data class ScanResultDto(
    val id: String,
    val status: MyAttendanceStatusDto,
    val alreadyRecorded: Boolean,
)

// GET /events/:eventId/attendance-qr: dönen QR. Süre dolunca yenisi istenir.
@Serializable
data class QrTokenDto(
    val token: String,
    val expiresAt: String,
)

// GET /events/:eventId/attendance: yönetici listesi. Yalnızca kabul edilmiş başvurular.
@Serializable
data class EventAttendanceDto(
    val id: String,
    val status: MyAttendanceStatusDto? = null,
    val application: AttendanceApplicationDto,
)

@Serializable
data class AttendanceApplicationDto(
    val id: String,
    val user: AttendanceUserDto,
)

@Serializable
data class AttendanceUserDto(
    val id: String,
    val firstName: String,
    val lastName: String,
    val email: String,
    val studentNumber: String,
)

// PATCH /attendance/:id: yönetici düzeltmesi. Sistem NULL'a dönüş yapmaz; yalnızca iki sonuç gönderilir.
@Serializable
data class UpdateAttendanceRequest(val status: MyAttendanceStatusDto)

@Serializable
data class AttendanceUpdateDto(
    val id: String,
    val status: MyAttendanceStatusDto? = null,
)
