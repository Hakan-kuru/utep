package com.hakankuru.utep_android.features.events.ui

import com.hakankuru.utep_android.features.events.data.ApplicationTypeDto
import com.hakankuru.utep_android.features.events.data.EventDto
import com.hakankuru.utep_android.features.events.data.EventStatusDto
import com.hakankuru.utep_android.features.events.data.EventTypeDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Instant

class ApplicationTypeEditTest {

    private val event = EventDto(
        id = "ev-1",
        clubId = "club-1",
        name = "Test",
        eventType = EventTypeDto.PHYSICAL,
        startAt = "2027-01-10T10:00:00.000Z",
        endAt = "2027-01-10T12:00:00.000Z",
        applicationStartAt = "2027-01-01T10:00:00.000Z",
        applicationEndAt = "2027-01-09T10:00:00.000Z",
        applicationType = ApplicationTypeDto.PUBLIC,
        status = EventStatusDto.PUBLISHED,
        createdAt = "2026-12-01T00:00:00.000Z",
        updatedAt = "2026-12-01T00:00:00.000Z",
    )

    @Test
    fun `application type can change before applications open`() {
        assertNull(validateApplicationType(event, ApplicationTypeDto.APPROVAL_REQUIRED, Instant.parse("2026-12-30T00:00:00Z")))
    }

    @Test
    fun `application type is locked once applications open`() {
        assertEquals(
            "Başvuru başladıktan sonra başvuru türü değiştirilemez",
            validateApplicationType(event, ApplicationTypeDto.APPROVAL_REQUIRED, Instant.parse("2027-01-02T00:00:00Z")),
        )
    }

    @Test
    fun `unchanged type is always accepted`() {
        assertNull(validateApplicationType(event, ApplicationTypeDto.PUBLIC, Instant.parse("2027-01-02T00:00:00Z")))
    }
}
