package com.hakankuru.utep_android.features.admin.data

import com.hakankuru.utep_android.features.clubs.data.PresidencyTransferDto
import com.hakankuru.utep_android.features.clubs.data.clubCall
import javax.inject.Inject

class AdminPresidencyRepository @Inject constructor(private val api: AdminApi) {

    suspend fun pending(): Result<List<AdminPresidencyTransferDto>> =
        clubCall { api.listPresidencyTransfers() }

    suspend fun approve(transferId: String): Result<PresidencyTransferDto> =
        clubCall { api.approvePresidencyTransfer(transferId) }

    suspend fun reject(transferId: String): Result<PresidencyTransferDto> =
        clubCall { api.rejectPresidencyTransfer(transferId) }
}
