package com.hakankuru.utep_android.features.admin.data

import com.hakankuru.utep_android.features.clubs.data.clubCall
import javax.inject.Inject

class AdminClubCreationRepository @Inject constructor(private val api: AdminApi) {

    suspend fun searchUsers(query: String): Result<List<AdminUserDto>> =
        clubCall { api.searchUsers(query) }

    suspend fun createClub(name: String, description: String?, presidentId: String): Result<AdminCreatedClubDto> =
        clubCall {
            api.createClub(
                AdminCreateClubRequest(name = name, description = description, presidentId = presidentId),
            )
        }
}
