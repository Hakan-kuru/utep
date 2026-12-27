package com.hakankuru.utep_android.features.events.ui

import com.hakankuru.utep_android.features.events.data.EventDto
import com.hakankuru.utep_android.features.events.data.EventStatusDto
import com.hakankuru.utep_android.features.events.data.MyApplicationStatusDto
import com.hakankuru.utep_android.features.events.data.parseIsoInstant
import java.time.Instant

enum class ApplyAction { APPLY, WITHDRAW, NONE }

// Backend kuralları (applications.service.ts) burada yalnızca arayüzü belirler; kararı sunucu verir.
// Başvuru: yayında, başvuru penceresi açık, etkinlik başlamamış ve aktif/geri çekilmiş başvuru yok.
// Geri çekme: aktif başvuru varken ve etkinlik başlamadan önce.
internal fun EventDto.applyAction(now: Instant): ApplyAction {
    if (status != EventStatusDto.PUBLISHED) return ApplyAction.NONE
    val start = parseIsoInstant(startAt) ?: return ApplyAction.NONE
    if (!now.isBefore(start)) return ApplyAction.NONE

    return when (applicationStatus) {
        MyApplicationStatusDto.PENDING,
        MyApplicationStatusDto.ACCEPTED,
        MyApplicationStatusDto.WAITLISTED -> ApplyAction.WITHDRAW
        // Reddedilen başvuru yeniden yapılamaz.
        MyApplicationStatusDto.REJECTED -> ApplyAction.NONE
        MyApplicationStatusDto.WITHDRAWN, null -> {
            val open = parseIsoInstant(applicationStartAt)
            val close = parseIsoInstant(applicationEndAt)
            if (open != null && close != null && !now.isBefore(open) && !now.isAfter(close)) {
                ApplyAction.APPLY
            } else {
                ApplyAction.NONE
            }
        }
    }
}
