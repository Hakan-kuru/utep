package com.hakankuru.utep_android.features.admin.data

import com.hakankuru.utep_android.features.clubs.data.clubCall
import javax.inject.Inject

class AdminClubApplicationRepository @Inject constructor(private val api: AdminApi) {

    suspend fun pendingApplications(): Result<List<AdminClubApplicationDto>> =
        clubCall { api.listClubApplications(status = "PENDING") }

    suspend fun approve(applicationId: String): Result<ClubApplicationDecisionDto> =
        clubCall { api.approveClubApplication(applicationId) }

    suspend fun reject(applicationId: String): Result<ClubApplicationDecisionDto> =
        clubCall { api.rejectClubApplication(applicationId) }
}
