package com.hakankuru.utep_android.features.clubs.ui

import com.hakankuru.utep_android.features.clubs.data.ClubRoleDto
import com.hakankuru.utep_android.features.clubs.data.MemberCandidateDto

// Backend yetki kuralları (clubs.service.ts) ile aynıdır; yetki yine backend'de zorlanır.
// Başkan: başkan yardımcısı ve yönetici atar/çıkarır; başkanın kendi rolü değişmez.
// Başkan yardımcısı: yalnızca yönetici atar/çıkarır. Yönetici: yönetemez.

internal fun canManageMembers(myRole: ClubRoleDto): Boolean =
    myRole == ClubRoleDto.PRESIDENT || myRole == ClubRoleDto.VICE_PRESIDENT

internal fun canRemove(myRole: ClubRoleDto, targetRole: ClubRoleDto): Boolean = when (myRole) {
    ClubRoleDto.PRESIDENT -> targetRole != ClubRoleDto.PRESIDENT
    ClubRoleDto.VICE_PRESIDENT -> targetRole == ClubRoleDto.MANAGER
    ClubRoleDto.MANAGER -> false
}

// Adayın şu an alabileceği roller. Başkan aday olan kişiyi asla yeniden atamaz.
internal fun assignableRoles(myRole: ClubRoleDto, candidate: MemberCandidateDto): List<ClubRoleDto> {
    if (candidate.clubRole == ClubRoleDto.PRESIDENT) return emptyList()
    val allowed = when (myRole) {
        ClubRoleDto.PRESIDENT -> listOf(ClubRoleDto.VICE_PRESIDENT, ClubRoleDto.MANAGER)
        ClubRoleDto.VICE_PRESIDENT -> listOf(ClubRoleDto.MANAGER)
        ClubRoleDto.MANAGER -> emptyList()
    }
    // Zaten o rolde olan kişiye aynı rolü tekrar atamanın anlamı yok.
    return allowed.filter { it != candidate.clubRole }
}
