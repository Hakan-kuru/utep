package com.hakankuru.utep_android.features.events.ui

import com.hakankuru.utep_android.features.events.data.ApplicationTypeDto
import com.hakankuru.utep_android.features.events.data.CreateEventRequest
import com.hakankuru.utep_android.features.events.data.EventTypeDto
import com.hakankuru.utep_android.features.events.data.parseEventDate
import java.time.ZoneId

// Backend kuralları (events.schemas.ts, event.rules.ts) burada da uygulanır; sunucu yine de doğrular.
internal const val EVENT_NAME_MAX = 200
internal const val EVENT_DESCRIPTION_MAX = 5000
internal const val EVENT_LOCATION_MAX = 300
internal const val EVENT_DATE_HINT = "gg.aa.yyyy SS:dd"

enum class EventField {
    NAME, DESCRIPTION, IMAGE, LOCATION, ONLINE_LINK,
    APPLICATION_START, APPLICATION_END, START, END, CAPACITY,
}

data class NewEventForm(
    val name: String = "",
    val description: String = "",
    val image: String = "",
    val eventType: EventTypeDto = EventTypeDto.PHYSICAL,
    val location: String = "",
    val onlineLink: String = "",
    val startAt: String = "",
    val endAt: String = "",
    val applicationStartAt: String = "",
    val applicationEndAt: String = "",
    val applicationType: ApplicationTypeDto = ApplicationTypeDto.PUBLIC,
    val capacity: String = "",
)

sealed interface NewEventResult {
    data class Valid(val request: CreateEventRequest) : NewEventResult
    data class Invalid(val errors: Map<EventField, String>) : NewEventResult
}

// Tek noktada doğrulama ve gövde üretimi. Tarihler cihazın saat diliminde girilir, UTC ISO olarak gönderilir.
internal fun NewEventForm.validate(zone: ZoneId = ZoneId.systemDefault()): NewEventResult {
    val errors = linkedMapOf<EventField, String>()

    val cleanName = this.name.trim()
    when {
        cleanName.isEmpty() -> errors[EventField.NAME] = "Etkinlik adı zorunlu"
        cleanName.length > EVENT_NAME_MAX -> errors[EventField.NAME] = "Etkinlik adı en fazla $EVENT_NAME_MAX karakter olabilir"
    }

    val cleanDescription = this.description.trim()
    if (cleanDescription.length > EVENT_DESCRIPTION_MAX) {
        errors[EventField.DESCRIPTION] = "Açıklama en fazla $EVENT_DESCRIPTION_MAX karakter olabilir"
    }

    val cleanImage = this.image.trim().ifEmpty { null }
    if (cleanImage != null && !cleanImage.isWebLink()) {
        errors[EventField.IMAGE] = "Geçerli bir bağlantı girin (http:// veya https://)"
    }

    var cleanLocation: String? = null
    var cleanLink: String? = null
    when (this.eventType) {
        EventTypeDto.PHYSICAL -> {
            val value = this.location.trim()
            when {
                value.isEmpty() -> errors[EventField.LOCATION] = "Fiziksel etkinlik için konum zorunlu"
                value.length > EVENT_LOCATION_MAX -> errors[EventField.LOCATION] = "Konum en fazla $EVENT_LOCATION_MAX karakter olabilir"
                else -> cleanLocation = value
            }
        }
        EventTypeDto.ONLINE -> {
            val value = this.onlineLink.trim()
            when {
                value.isEmpty() -> errors[EventField.ONLINE_LINK] = "Online etkinlik için bağlantı zorunlu"
                !value.isWebLink() -> errors[EventField.ONLINE_LINK] = "Geçerli bir bağlantı girin (http:// veya https://)"
                else -> cleanLink = value
            }
        }
    }

    val applicationStart = parseEventDate(this.applicationStartAt, zone)
    val applicationEnd = parseEventDate(this.applicationEndAt, zone)
    val start = parseEventDate(this.startAt, zone)
    val end = parseEventDate(this.endAt, zone)
    if (applicationStart == null) errors[EventField.APPLICATION_START] = "Tarihi $EVENT_DATE_HINT biçiminde girin"
    if (applicationEnd == null) errors[EventField.APPLICATION_END] = "Tarihi $EVENT_DATE_HINT biçiminde girin"
    if (start == null) errors[EventField.START] = "Tarihi $EVENT_DATE_HINT biçiminde girin"
    if (end == null) errors[EventField.END] = "Tarihi $EVENT_DATE_HINT biçiminde girin"

    if (applicationStart != null && applicationEnd != null && !applicationStart.isBefore(applicationEnd)) {
        errors[EventField.APPLICATION_END] = "Başvuru bitişi, başvuru başlangıcından sonra olmalı"
    }
    if (applicationEnd != null && start != null && !applicationEnd.isBefore(start)) {
        errors[EventField.START] = "Başlangıç, başvuru bitişinden sonra olmalı"
    }
    if (start != null && end != null && !start.isBefore(end)) {
        errors[EventField.END] = "Bitiş, başlangıçtan sonra olmalı"
    }

    val cleanCapacity = this.capacity.trim()
    var capacityValue: Int? = null
    if (cleanCapacity.isNotEmpty()) {
        capacityValue = cleanCapacity.toIntOrNull()?.takeIf { it > 0 }
        if (capacityValue == null) errors[EventField.CAPACITY] = "Kapasite pozitif bir sayı olmalı"
    }

    if (errors.isNotEmpty() || applicationStart == null || applicationEnd == null || start == null || end == null) {
        return NewEventResult.Invalid(errors)
    }

    return NewEventResult.Valid(
        CreateEventRequest(
            name = cleanName,
            description = cleanDescription.ifEmpty { null },
            image = cleanImage,
            eventType = this.eventType,
            location = cleanLocation,
            onlineLink = cleanLink,
            startAt = start.toString(),
            endAt = end.toString(),
            applicationStartAt = applicationStart.toString(),
            applicationEndAt = applicationEnd.toString(),
            applicationType = this.applicationType,
            capacity = capacityValue,
        ),
    )
}

private fun String.isWebLink(): Boolean =
    startsWith("http://") || startsWith("https://")
