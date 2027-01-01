package com.hakankuru.utep_android.features.events.ui

import com.hakankuru.utep_android.features.events.data.ApplicationTypeDto
import com.hakankuru.utep_android.features.events.data.EventDto
import com.hakankuru.utep_android.features.events.data.EventStatusDto
import com.hakankuru.utep_android.features.events.data.EventTypeDto
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

class EventManagementRulesTest {

    // Başvuru 1 Ocak'ta açılır, etkinlik 10 Ocak'ta başlar.
    private val applicationStart = "2027-01-01T00:00:00.000Z"
    private val start = "2027-01-10T00:00:00.000Z"

    private fun event(status: EventStatusDto = EventStatusDto.PUBLISHED) = EventDto(
        id = "ev-1",
        clubId = "club-1",
        name = "Test",
        eventType = EventTypeDto.PHYSICAL,
        startAt = start,
        endAt = "2027-01-10T02:00:00.000Z",
        applicationStartAt = applicationStart,
        applicationEndAt = "2027-01-09T00:00:00.000Z",
        applicationType = ApplicationTypeDto.PUBLIC,
        status = status,
        createdAt = "2026-12-01T00:00:00.000Z",
        updatedAt = "2026-12-01T00:00:00.000Z",
    )

    private fun at(iso: String) = Instant.parse(iso)

    @Test
    fun `published event can be cancelled before it starts`() {
        assertTrue(canCancelEvent(event(), at("2026-12-30T00:00:00Z")))
    }

    @Test
    fun `event cannot be cancelled after it started`() {
        assertFalse(canCancelEvent(event(), at("2027-01-10T00:00:01Z")))
    }

    @Test
    fun `cancelled event cannot be cancelled again`() {
        assertFalse(canCancelEvent(event(EventStatusDto.CANCELLED), at("2026-12-30T00:00:00Z")))
    }

    @Test
    fun `event without applications can be deleted before application period starts`() {
        assertTrue(canDeleteEvent(event(), hasApplications = false, now = at("2026-12-30T00:00:00Z")))
    }

    @Test
    fun `event with applications cannot be deleted even before applications start`() {
        assertFalse(canDeleteEvent(event(), hasApplications = true, now = at("2026-12-30T00:00:00Z")))
    }

    @Test
    fun `event cannot be deleted once applications have started`() {
        assertFalse(canDeleteEvent(event(), hasApplications = false, now = at("2027-01-02T00:00:00Z")))
    }
}
