package com.hakankuru.utep_android.features.clubs.ui

import com.hakankuru.utep_android.features.clubs.data.ClubRoleDto

// Backend (clubs.service.ts updateInfo): yalnızca başkan ve başkan yardımcısı düzenler; kulüp onaylı olmalı.
internal fun canEditClubInfo(role: ClubRoleDto): Boolean =
    role == ClubRoleDto.PRESIDENT || role == ClubRoleDto.VICE_PRESIDENT

// Ad 2–120 karakter, açıklama en çok 2000 karakter (updateClubSchema ile aynı).
internal fun validateClubInfo(name: String, description: String): String? {
    val trimmedName = name.trim()
    if (trimmedName.length < 2) return "Kulüp adı en az 2 karakter olmalı"
    if (trimmedName.length > 120) return "Kulüp adı en fazla 120 karakter olabilir"
    if (description.trim().length > 2000) return "Açıklama en fazla 2000 karakter olabilir"
    return null
}
