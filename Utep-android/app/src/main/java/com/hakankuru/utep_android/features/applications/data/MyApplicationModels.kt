package com.hakankuru.utep_android.features.applications.data

import com.hakankuru.utep_android.features.events.data.EventStatusDto
import com.hakankuru.utep_android.features.events.data.MyApplicationStatusDto
import kotlinx.serialization.Serializable

// Backend: GET /me/applications (applicationSelect + event özeti). Geçmiş, geri çekilmiş ve reddedilmiş başvurular dahildir.
@Serializable
data class MyApplicationDto(
    val id: String,
    val eventId: String,
    val status: MyApplicationStatusDto,
    val appliedAt: String,
    val rejectionReason: String? = null,
    val event: ApplicationEventDto? = null,
)

@Serializable
data class ApplicationEventDto(
    val id: String,
    val name: String,
    val startAt: String,
    val endAt: String,
    val status: EventStatusDto,
)
