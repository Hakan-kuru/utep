package com.hakankuru.utep_android.features.events.ui

import com.hakankuru.utep_android.features.events.data.ApplicationTypeDto
import com.hakankuru.utep_android.features.events.data.EventDto
import com.hakankuru.utep_android.features.events.data.EventStatusDto
import com.hakankuru.utep_android.features.events.data.EventTypeDto
import com.hakankuru.utep_android.features.events.data.formatEventDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Instant

class EditEventDatesTest {

    private val startIso = "2027-01-10T10:00:00.000Z"
    private val endIso = "2027-01-10T12:00:00.000Z"
    private val appStartIso = "2027-01-01T10:00:00.000Z"
    private val appEndIso = "2027-01-09T10:00:00.000Z"

    private val event = EventDto(
        id = "ev-1",
        clubId = "club-1",
        name = "Test",
        eventType = EventTypeDto.PHYSICAL,
        startAt = startIso,
        endAt = endIso,
        applicationStartAt = appStartIso,
        applicationEndAt = appEndIso,
        applicationType = ApplicationTypeDto.PUBLIC,
        status = EventStatusDto.PUBLISHED,
        createdAt = "2026-12-01T00:00:00.000Z",
        updatedAt = "2026-12-01T00:00:00.000Z",
    )

    private val s = formatEventDate(startIso)
    private val e = formatEventDate(endIso)
    private val a = formatEventDate(appStartIso)
    private val ae = formatEventDate(appEndIso)
    private val before = Instant.parse("2026-12-30T00:00:00Z")
    private val afterAppOpen = Instant.parse("2027-01-02T00:00:00Z")

    @Test
    fun `unchanged dates pass validation`() {
        assertNull(validateEditDates(event, s, e, a, ae, before))
    }

    @Test
    fun `malformed date is rejected`() {
        assertEquals(
            "Tarih biçimi gg.aa.yyyy SS:dd olmalı",
            validateEditDates(event, "yarın", e, a, ae, before),
        )
    }

    @Test
    fun `application start cannot change once applications are open`() {
        assertEquals(
            "Başvuru başladıktan sonra başvuru başlangıcı değiştirilemez",
            validateEditDates(event, s, e, "05.01.2027 10:00", ae, afterAppOpen),
        )
    }

    @Test
    fun `event dates can change before the event starts`() {
        assertNull(validateEditDates(event, "11.01.2027 10:00", "11.01.2027 12:00", a, ae, before))
    }
}
