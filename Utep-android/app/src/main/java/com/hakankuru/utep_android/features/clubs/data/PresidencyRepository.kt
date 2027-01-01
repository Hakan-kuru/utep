package com.hakankuru.utep_android.features.clubs.data

import javax.inject.Inject

class PresidencyRepository @Inject constructor(private val api: PresidencyApi) {

    suspend fun request(clubId: String, candidateId: String): Result<PresidencyTransferDto> =
        clubCall { api.request(clubId, CreatePresidencyTransferRequest(candidateId)) }

    suspend fun listForClub(clubId: String): Result<List<PresidencyTransferDto>> =
        clubCall { api.listForClub(clubId) }

    suspend fun cancel(transferId: String): Result<PresidencyTransferDto> =
        clubCall { api.cancel(transferId) }
}
