package com.hakankuru.utep_android.features.applications.ui

import com.hakankuru.utep_android.features.events.data.ApplicationTypeDto
import com.hakankuru.utep_android.features.events.data.MyApplicationStatusDto

enum class ManagerAction { ACCEPT, REJECT, WAITLIST }

// Backend geçişleri (applications.service.ts decide): kabul PENDING/REJECTED'dan, red PENDING/ACCEPTED'dan,
// bekleme yalnızca sınırlı APPROVAL_REQUIRED etkinlikte PENDING'den. Bekleme listesindeki kişi yer açılınca kendiliğinden kabul edilir.
internal fun availableManagerActions(
    status: MyApplicationStatusDto,
    waitlistAllowed: Boolean,
): List<ManagerAction> = when (status) {
    MyApplicationStatusDto.PENDING ->
        listOfNotNull(ManagerAction.ACCEPT, ManagerAction.REJECT, ManagerAction.WAITLIST.takeIf { waitlistAllowed })
    MyApplicationStatusDto.ACCEPTED -> listOf(ManagerAction.REJECT)
    MyApplicationStatusDto.REJECTED -> listOf(ManagerAction.ACCEPT)
    MyApplicationStatusDto.WAITLISTED, MyApplicationStatusDto.WITHDRAWN -> emptyList()
}

internal fun isWaitlistAllowed(applicationType: ApplicationTypeDto, capacity: Int?): Boolean =
    applicationType == ApplicationTypeDto.APPROVAL_REQUIRED && capacity != null
