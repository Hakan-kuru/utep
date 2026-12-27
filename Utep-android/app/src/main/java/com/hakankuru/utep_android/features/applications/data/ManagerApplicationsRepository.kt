package com.hakankuru.utep_android.features.applications.data

import com.hakankuru.utep_android.features.clubs.data.clubCall
import javax.inject.Inject

class ManagerApplicationsRepository @Inject constructor(private val api: ManagerApplicationsApi) {

    suspend fun forEvent(eventId: String): Result<List<ManagerApplicationDto>> =
        clubCall { api.forEvent(eventId) }

    suspend fun accept(applicationId: String): Result<ApplicationDto> =
        clubCall { api.accept(applicationId) }

    suspend fun reject(applicationId: String, reason: String? = null): Result<ApplicationDto> =
        clubCall { api.reject(applicationId, RejectApplicationRequest(reason)) }

    suspend fun waitlist(applicationId: String): Result<ApplicationDto> =
        clubCall { api.waitlist(applicationId) }
}
