package com.hakankuru.utep_android.features.clubs.data

import javax.inject.Inject

class ClubApplicationRepository @Inject constructor(private val api: ClubApplicationsApi) {

    // Temsilci alanı gönderilmez: başvuruyu yapan kullanıcı temsilci olur.
    suspend fun apply(name: String, description: String?): Result<ClubApplicationDto> =
        clubCall { api.apply(CreateClubApplicationRequest(name = name, description = description)) }
}
