package com.hakankuru.utep_android.features.clubs.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Backend: src/clubs/presidency.* (devir talebi). Talebi admin onaylar veya reddeder; mobil yalnızca talep eder ve iptal eder.

@Serializable
enum class PresidencyStatusDto {
    @SerialName("PENDING") PENDING,
    @SerialName("APPROVED") APPROVED,
    @SerialName("REJECTED") REJECTED,
    @SerialName("CANCELLED") CANCELLED,
}

@Serializable
data class PresidencyTransferDto(
    val id: String,
    val clubId: String,
    val requestedById: String,
    val candidateId: String,
    val status: PresidencyStatusDto,
    val createdAt: String,
    val decidedAt: String? = null,
    val decidedById: String? = null,
)

@Serializable
data class CreatePresidencyTransferRequest(
    val candidateId: String,
)
