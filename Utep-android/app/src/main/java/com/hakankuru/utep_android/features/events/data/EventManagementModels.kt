package com.hakankuru.utep_android.features.events.data

import kotlinx.serialization.Serializable

// Backend: utep-backend/src/events/events.schemas.ts (createEventSchema).
// Opsiyonel alanlar null ise gövdeye hiç yazılmaz; zod null'ı kabul etmez.
// Json ayarında encodeDefaults kapalı olduğu için varsayılan null alanlar atlanır.
@Serializable
data class CreateEventRequest(
    val name: String,
    val description: String? = null,
    val image: String? = null,
    val eventType: EventTypeDto,
    val location: String? = null,
    val onlineLink: String? = null,
    val startAt: String,
    val endAt: String,
    val applicationStartAt: String,
    val applicationEndAt: String,
    val applicationType: ApplicationTypeDto,
    val capacity: Int? = null,
)

// Backend: PATCH /events/:eventId (updateEventSchema). Yalnızca gönderilen alanlar değişir; null alanlar gövdeye yazılmaz.
// Not: kontenjanı kaldırmak (null) bu istemciden yapılamaz; yalnızca pozitif sayı gönderilir.
// Tarihler ISO-8601 (UTC). Yalnızca değişen tarihler gönderilir; başvuru açıldıktan sonra applicationStartAt gönderilirse sunucu reddeder.
@Serializable
data class UpdateEventRequest(
    val description: String? = null,
    val location: String? = null,
    val onlineLink: String? = null,
    val capacity: Int? = null,
    val startAt: String? = null,
    val endAt: String? = null,
    val applicationStartAt: String? = null,
    val applicationEndAt: String? = null,
    // Yalnızca başvuru başlamadan önce değiştirilebilir.
    val applicationType: ApplicationTypeDto? = null,
)
