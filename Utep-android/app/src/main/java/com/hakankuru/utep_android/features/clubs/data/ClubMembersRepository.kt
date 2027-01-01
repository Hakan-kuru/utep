package com.hakankuru.utep_android.features.clubs.data

import javax.inject.Inject

class ClubMembersRepository @Inject constructor(private val api: ClubMembersApi) {

    suspend fun managedClubs(): Result<List<ManagedClubDto>> =
        clubCall { api.managedClubs() }

    suspend fun updateInfo(clubId: String, name: String, description: String): Result<ClubInfoDto> =
        clubCall { api.updateInfo(clubId, UpdateClubRequest(name = name, description = description)) }

    suspend fun members(clubId: String): Result<List<ClubMemberDto>> =
        clubCall { api.members(clubId) }

    suspend fun candidates(clubId: String, query: String): Result<List<MemberCandidateDto>> =
        clubCall { api.candidates(clubId, query) }

    suspend fun addMember(clubId: String, userId: String, role: ClubRoleDto): Result<Unit> =
        clubCall { api.addMember(clubId, AddMemberRequest(userId = userId, role = role)) }

    suspend fun removeMember(clubId: String, userId: String): Result<Unit> =
        clubCall { api.removeMember(clubId, userId) }
}
