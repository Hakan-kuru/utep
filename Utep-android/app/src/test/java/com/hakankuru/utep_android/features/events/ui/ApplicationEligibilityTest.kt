package com.hakankuru.utep_android.features.events.ui

import com.hakankuru.utep_android.features.events.data.ApplicationTypeDto
import com.hakankuru.utep_android.features.events.data.EventDto
import com.hakankuru.utep_android.features.events.data.EventStatusDto
import com.hakankuru.utep_android.features.events.data.EventTypeDto
import com.hakankuru.utep_android.features.events.data.MyApplicationStatusDto
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant

// Başvuru penceresi 1–9 Ocak 2027, etkinlik 10 Ocak 2027 10:00 UTC'de başlıyor.
private fun event(
    status: EventStatusDto = EventStatusDto.PUBLISHED,
    applicationStatus: MyApplicationStatusDto? = null,
) = EventDto(
    id = "e1",
    clubId = "c1",
    name = "Hackathon",
    eventType = EventTypeDto.PHYSICAL,
    startAt = "2027-01-10T10:00:00.000Z",
    endAt = "2027-01-10T12:00:00.000Z",
    applicationStartAt = "2027-01-01T00:00:00.000Z",
    applicationEndAt = "2027-01-09T00:00:00.000Z",
    applicationType = ApplicationTypeDto.PUBLIC,
    status = status,
    createdAt = "2026-12-01T00:00:00.000Z",
    updatedAt = "2026-12-01T00:00:00.000Z",
    applicationStatus = applicationStatus,
)

private val IN_WINDOW: Instant = Instant.parse("2027-01-05T12:00:00Z")
private val BEFORE_WINDOW: Instant = Instant.parse("2026-12-31T12:00:00Z")
private val AFTER_WINDOW: Instant = Instant.parse("2027-01-09T12:00:00Z").plusSeconds(60)
private val AFTER_START: Instant = Instant.parse("2027-01-10T10:30:00Z")

class ApplicationEligibilityTest {

    @Test
    fun `open window without an application offers apply`() {
        assertEquals(ApplyAction.APPLY, event().applyAction(IN_WINDOW))
    }

    @Test
    fun `apply is not offered before the window opens or after it closes`() {
        assertEquals(ApplyAction.NONE, event().applyAction(BEFORE_WINDOW))
        assertEquals(ApplyAction.NONE, event().applyAction(AFTER_WINDOW))
    }

    @Test
    fun `an active application can be withdrawn only before the event starts`() {
        val accepted = event(applicationStatus = MyApplicationStatusDto.ACCEPTED)

        assertEquals(ApplyAction.WITHDRAW, accepted.applyAction(IN_WINDOW))
        assertEquals(ApplyAction.NONE, accepted.applyAction(AFTER_START))
    }

    @Test
    fun `pending and waitlisted applications can be withdrawn too`() {
        assertEquals(ApplyAction.WITHDRAW, event(applicationStatus = MyApplicationStatusDto.PENDING).applyAction(IN_WINDOW))
        assertEquals(ApplyAction.WITHDRAW, event(applicationStatus = MyApplicationStatusDto.WAITLISTED).applyAction(IN_WINDOW))
    }

    @Test
    fun `a rejected application cannot be resubmitted`() {
        assertEquals(ApplyAction.NONE, event(applicationStatus = MyApplicationStatusDto.REJECTED).applyAction(IN_WINDOW))
    }

    @Test
    fun `a withdrawn application can be submitted again while the window is open`() {
        assertEquals(ApplyAction.APPLY, event(applicationStatus = MyApplicationStatusDto.WITHDRAWN).applyAction(IN_WINDOW))
    }

    @Test
    fun `cancelled events offer nothing`() {
        assertEquals(ApplyAction.NONE, event(status = EventStatusDto.CANCELLED).applyAction(IN_WINDOW))
    }
}
