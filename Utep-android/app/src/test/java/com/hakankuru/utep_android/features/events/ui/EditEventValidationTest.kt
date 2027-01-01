package com.hakankuru.utep_android.features.events.ui

import com.hakankuru.utep_android.features.events.data.ApplicationTypeDto
import com.hakankuru.utep_android.features.events.data.EventDto
import com.hakankuru.utep_android.features.events.data.EventStatusDto
import com.hakankuru.utep_android.features.events.data.EventTypeDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Instant

class EditEventValidationTest {

    private val applicationStart = "2027-01-01T00:00:00.000Z"

    private fun event(type: EventTypeDto = EventTypeDto.PHYSICAL, capacity: Int? = 50) = EventDto(
        id = "ev-1",
        clubId = "club-1",
        name = "Test",
        eventType = type,
        startAt = "2027-01-10T00:00:00.000Z",
        endAt = "2027-01-10T02:00:00.000Z",
        applicationStartAt = applicationStart,
        applicationEndAt = "2027-01-09T00:00:00.000Z",
        applicationType = ApplicationTypeDto.PUBLIC,
        capacity = capacity,
        status = EventStatusDto.PUBLISHED,
        createdAt = "2026-12-01T00:00:00.000Z",
        updatedAt = "2026-12-01T00:00:00.000Z",
    )

    private val before = Instant.parse("2026-12-30T00:00:00Z")
    private val afterApplicationsOpen = Instant.parse("2027-01-02T00:00:00Z")

    @Test
    fun `physical event needs a location`() {
        assertEquals("Konum boş bırakılamaz", validateEditForm(event(), " ", "", "", before))
    }

    @Test
    fun `online event needs an http link`() {
        val error = validateEditForm(event(EventTypeDto.ONLINE), "", "meet.example.com", "", before)
        assertEquals(true, error?.startsWith("Geçerli bir bağlantı"))
        assertNull(validateEditForm(event(EventTypeDto.ONLINE), "", "https://meet.example.com", "", before))
    }

    @Test
    fun `blank capacity leaves it unchanged`() {
        assertNull(validateEditForm(event(), "Salon", "", "", afterApplicationsOpen))
    }

    @Test
    fun `capacity must be a positive number`() {
        assertEquals("Kontenjan pozitif bir sayı olmalı", validateEditForm(event(), "Salon", "", "0", before))
    }

    @Test
    fun `capacity can be decreased before applications open`() {
        assertNull(validateEditForm(event(capacity = 50), "Salon", "", "20", before))
    }

    @Test
    fun `capacity can only increase once applications are open`() {
        assertEquals(
            "Başvuru başladıktan sonra kontenjan yalnızca artırılabilir",
            validateEditForm(event(capacity = 50), "Salon", "", "20", afterApplicationsOpen),
        )
        assertNull(validateEditForm(event(capacity = 50), "Salon", "", "60", afterApplicationsOpen))
    }
}
