package com.hakankuru.utep_android.features.applications.data

import com.hakankuru.utep_android.features.events.data.MyApplicationStatusDto
import kotlinx.serialization.Serializable

// Backend: utep-backend/src/applications (applicationSelect). Öğrencinin kendi başvurusu.
@Serializable
data class ApplicationDto(
    val id: String,
    val eventId: String,
    val userId: String,
    val status: MyApplicationStatusDto,
    val appliedAt: String,
    val rejectionReason: String? = null,
)
