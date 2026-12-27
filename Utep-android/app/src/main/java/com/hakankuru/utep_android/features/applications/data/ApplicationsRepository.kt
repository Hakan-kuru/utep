package com.hakankuru.utep_android.features.applications.data

import com.hakankuru.utep_android.features.clubs.data.clubCall
import javax.inject.Inject

class ApplicationsRepository @Inject constructor(private val api: ApplicationsApi) {

    suspend fun apply(eventId: String): Result<ApplicationDto> =
        clubCall { api.apply(eventId) }

    suspend fun withdraw(eventId: String): Result<ApplicationDto> =
        clubCall { api.withdraw(eventId) }

    suspend fun listMine(): Result<List<MyApplicationDto>> =
        clubCall { api.listMine() }
}
