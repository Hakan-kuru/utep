package com.hakankuru.utep_android.features.attendance.data

import com.hakankuru.utep_android.features.clubs.data.clubCall
import com.hakankuru.utep_android.features.events.data.MyAttendanceStatusDto
import javax.inject.Inject

class AttendanceRepository @Inject constructor(private val api: AttendanceApi) {

    suspend fun listMine(): Result<List<MyAttendanceDto>> =
        clubCall { api.listMine() }

    suspend fun scan(token: String): Result<ScanResultDto> =
        clubCall { api.scan(ScanRequest(token)) }

    suspend fun listForEvent(eventId: String): Result<List<EventAttendanceDto>> =
        clubCall { api.listForEvent(eventId) }

    suspend fun currentQr(eventId: String): Result<QrTokenDto> =
        clubCall { api.currentQr(eventId) }

    suspend fun update(attendanceId: String, status: MyAttendanceStatusDto): Result<AttendanceUpdateDto> =
        clubCall { api.update(attendanceId, UpdateAttendanceRequest(status)) }
}
