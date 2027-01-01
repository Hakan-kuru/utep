package com.hakankuru.utep_android.features.events.ui

import com.hakankuru.utep_android.features.events.data.EventDto
import com.hakankuru.utep_android.features.events.data.EventStatusDto
import com.hakankuru.utep_android.features.events.data.parseIsoInstant
import java.time.Instant

// UC02 kuralları (docs/api-endpoints/UC02-creating-and-managing-an-event.md).
// Sunucu aynı kuralları ayrıca uygular; burada yalnızca olmayacak işlem düğmelerini gizlemek için kullanılır.

// İptal: etkinlik yayınlanmış ve henüz başlamamış olmalı.
internal fun canCancelEvent(event: EventDto, now: Instant): Boolean {
    if (event.status != EventStatusDto.PUBLISHED) return false
    val start = parseIsoInstant(event.startAt) ?: return false
    return now.isBefore(start)
}

// Düzenleme: yayınlanmış ve henüz başlamamış etkinlik (UC02 genel zaman sınırı).
internal fun canEditEvent(event: EventDto, now: Instant): Boolean = canCancelEvent(event, now)

// Silme: yayınlanmış, başvuru süreci başlamamış ve hiç başvuru kaydı olmayan etkinlik.
// Bunların dışındaki durumlarda etkinlik yalnızca iptal edilebilir.
internal fun canDeleteEvent(event: EventDto, hasApplications: Boolean, now: Instant): Boolean {
    if (event.status != EventStatusDto.PUBLISHED || hasApplications) return false
    val applicationStart = parseIsoInstant(event.applicationStartAt) ?: return false
    return now.isBefore(applicationStart)
}
