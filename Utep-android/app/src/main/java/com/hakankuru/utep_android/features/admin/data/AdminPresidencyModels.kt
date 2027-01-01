package com.hakankuru.utep_android.features.admin.data

import kotlinx.serialization.Serializable

// Backend: GET /admin/presidency-transfers (listPending). Yalnızca bekleyen talepler, en eski önce.
@Serializable
data class AdminPresidencyTransferDto(
    val id: String,
    val status: com.hakankuru.utep_android.features.clubs.data.PresidencyStatusDto,
    val createdAt: String,
    val club: AdminClubRefDto,
    val requestedBy: AdminPersonRefDto,
    val candidate: AdminPersonRefDto,
)

@Serializable
data class AdminClubRefDto(
    val id: String,
    val name: String,
)

@Serializable
data class AdminPersonRefDto(
    val id: String,
    val firstName: String,
    val lastName: String,
)
