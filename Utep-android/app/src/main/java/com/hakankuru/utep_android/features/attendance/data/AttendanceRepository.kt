package com.hakankuru.utep_android.features.attendance.data

import com.hakankuru.utep_android.features.clubs.data.clubCall
import javax.inject.Inject

class AttendanceRepository @Inject constructor(private val api: AttendanceApi) {

    suspend fun listMine(): Result<List<MyAttendanceDto>> =
        clubCall { api.listMine() }
}
