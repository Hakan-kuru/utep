package com.hakankuru.utep_android.features.events.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Backend: utep-backend/src/events (liste ve detay). Öğrenci görünümü; yönetici işlemleri club-management'tadır.

@Serializable
enum class EventTypeDto {
    @SerialName("PHYSICAL") PHYSICAL,
    @SerialName("ONLINE") ONLINE,
}

@Serializable
enum class EventStatusDto {
    @SerialName("PUBLISHED") PUBLISHED,
    @SerialName("COMPLETED") COMPLETED,
    @SerialName("CANCELLED") CANCELLED,
}

@Serializable
enum class ApplicationTypeDto {
    @SerialName("PUBLIC") PUBLIC,
    @SerialName("APPROVAL_REQUIRED") APPROVAL_REQUIRED,
}

@Serializable
enum class MyApplicationStatusDto {
    @SerialName("PENDING") PENDING,
    @SerialName("ACCEPTED") ACCEPTED,
    @SerialName("REJECTED") REJECTED,
    @SerialName("WAITLISTED") WAITLISTED,
    @SerialName("WITHDRAWN") WITHDRAWN,
}

@Serializable
enum class MyAttendanceStatusDto {
    @SerialName("ATTENDED") ATTENDED,
    @SerialName("NOT_ATTENDED") NOT_ATTENDED,
}

@Serializable
data class EventDto(
    val id: String,
    val clubId: String,
    val name: String,
    val description: String? = null,
    val image: String? = null,
    val eventType: EventTypeDto,
    val startAt: String,
    val endAt: String,
    val location: String? = null,
    // Backend yalnızca kabul edilmiş öğrenciye ve yöneticilere bağlantı döner; diğerlerine null.
    val onlineLink: String? = null,
    val applicationStartAt: String,
    val applicationEndAt: String,
    val applicationType: ApplicationTypeDto,
    val capacity: Int? = null,
    val status: EventStatusDto,
    val createdAt: String,
    val updatedAt: String,
    // Giriş yapmış kullanıcıya özel durumlar; anonim istekte null.
    val applicationStatus: MyApplicationStatusDto? = null,
    val attendanceStatus: MyAttendanceStatusDto? = null,
)
