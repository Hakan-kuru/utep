package com.hakankuru.utep_android.features.clubs.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Backend: utep-backend/src/clubs (üye listesi, aday arama, rol atama, çıkarma).
// Başkanın rolü yalnızca devir süreciyle değişir; mobil yalnızca VICE_PRESIDENT ve MANAGER atar.

@Serializable
enum class ClubRoleDto {
    @SerialName("PRESIDENT") PRESIDENT,
    @SerialName("VICE_PRESIDENT") VICE_PRESIDENT,
    @SerialName("MANAGER") MANAGER,
}

// me/managed-clubs yanıtı: kullanıcının yönettiği onaylı kulüpler ve kendi rolü.
@Serializable
data class ManagedClubDto(
    val id: String,
    val name: String,
    val description: String? = null,
    val role: ClubRoleDto,
)

@Serializable
data class MemberUserDto(
    val id: String,
    val firstName: String,
    val lastName: String,
    val studentNumber: String? = null,
)

@Serializable
data class ClubMemberDto(
    val id: String,
    val role: ClubRoleDto,
    val joinedAt: String,
    val user: MemberUserDto,
)

// Aday arama sonucu: kullanıcının bu kulüpteki aktif rolü yoksa clubRole null olur.
@Serializable
data class MemberCandidateDto(
    val id: String,
    val firstName: String,
    val lastName: String,
    val studentNumber: String? = null,
    val clubRole: ClubRoleDto? = null,
)

@Serializable
data class AddMemberRequest(
    val userId: String,
    val role: ClubRoleDto,
)
