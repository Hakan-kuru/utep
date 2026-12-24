package com.hakankuru.utep_android.features.admin.data

import com.hakankuru.utep_android.features.clubs.data.ClubApplicationStatusDto
import kotlinx.serialization.Serializable

// Backend: utep-backend/src/club-applications/club-applications.service.ts (listForAdmin, approve, reject).

@Serializable
data class AdminClubApplicationDto(
    val id: String,
    val name: String,
    val description: String? = null,
    val status: ClubApplicationStatusDto,
    val universityId: String,
    val applicantId: String,
    val representativeId: String,
    val clubId: String? = null,
    val createdAt: String,
    val reviewedAt: String? = null,
    val representative: RepresentativeDto,
)

@Serializable
data class RepresentativeDto(
    val id: String,
    val firstName: String,
    val lastName: String,
)

// approve / reject yanıtı: başvurunun yeni durumu ve onaylandıysa açılan kulübün kimliği.
@Serializable
data class ClubApplicationDecisionDto(
    val id: String,
    val status: ClubApplicationStatusDto,
    val clubId: String? = null,
)
