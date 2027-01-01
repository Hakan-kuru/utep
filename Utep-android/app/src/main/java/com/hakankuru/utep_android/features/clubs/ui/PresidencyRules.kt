package com.hakankuru.utep_android.features.clubs.ui

import com.hakankuru.utep_android.features.clubs.data.ClubMemberDto
import com.hakankuru.utep_android.features.clubs.data.ClubRoleDto
import com.hakankuru.utep_android.features.clubs.data.PresidencyStatusDto
import com.hakankuru.utep_android.features.clubs.data.PresidencyTransferDto

// Backend (presidency.service.ts) ile aynı kurallar; yetki ve tekil bekleyen talep sunucuda ayrıca kontrol edilir.

// Talep yalnızca başkan veya başkan yardımcısı tarafından oluşturulabilir.
internal fun canRequestTransfer(myRole: ClubRoleDto?): Boolean =
    myRole == ClubRoleDto.PRESIDENT || myRole == ClubRoleDto.VICE_PRESIDENT

// Aday: kulübün başka bir aktif üyesi; mevcut başkan aday olamaz.
internal fun transferCandidates(members: List<ClubMemberDto>, myUserId: String): List<ClubMemberDto> =
    members.filter { it.user.id != myUserId && it.role != ClubRoleDto.PRESIDENT }

// Bekleyen talep, talebi açan kişi veya başkan tarafından iptal edilebilir.
internal fun canCancelTransfer(transfer: PresidencyTransferDto, myUserId: String, myRole: ClubRoleDto?): Boolean {
    if (transfer.status != PresidencyStatusDto.PENDING) return false
    return transfer.requestedById == myUserId || myRole == ClubRoleDto.PRESIDENT
}

internal fun PresidencyStatusDto.label(): String = when (this) {
    PresidencyStatusDto.PENDING -> "Onay bekliyor"
    PresidencyStatusDto.APPROVED -> "Onaylandı"
    PresidencyStatusDto.REJECTED -> "Reddedildi"
    PresidencyStatusDto.CANCELLED -> "İptal edildi"
}
