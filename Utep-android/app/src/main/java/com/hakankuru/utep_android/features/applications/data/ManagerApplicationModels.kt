package com.hakankuru.utep_android.features.applications.data

import com.hakankuru.utep_android.features.events.data.MyApplicationStatusDto
import kotlinx.serialization.Serializable

// Backend: GET /events/:eventId/applications (yalnızca kulüp yöneticisi). Başvuran bilgisi dahildir.
@Serializable
data class ManagerApplicationDto(
    val id: String,
    val eventId: String,
    val status: MyApplicationStatusDto,
    val appliedAt: String,
    val rejectionReason: String? = null,
    val user: ApplicantDto? = null,
)

@Serializable
data class ApplicantDto(
    val id: String,
    val firstName: String,
    val lastName: String,
    val email: String? = null,
    val studentNumber: String? = null,
)

// Sebep isteğe bağlıdır; null ise gövdeye yazılmaz.
@Serializable
data class RejectApplicationRequest(val reason: String? = null)
