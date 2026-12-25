package com.hakankuru.utep_android.features.events.ui

import com.hakankuru.utep_android.features.events.data.ApplicationTypeDto
import com.hakankuru.utep_android.features.events.data.EventTypeDto
import com.hakankuru.utep_android.features.events.data.parseEventDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.ZoneId

private val ZONE: ZoneId = ZoneId.of("Europe/Istanbul")

// Yerel saat 10:00 Istanbul = 07:00 UTC.
private fun validPhysical() = NewEventForm(
    name = "  Yapay Zeka Semineri  ",
    description = "",
    location = "Mühendislik A-101",
    startAt = "10.01.2027 10:00",
    endAt = "10.01.2027 12:00",
    applicationStartAt = "01.01.2027 09:00",
    applicationEndAt = "05.01.2027 18:00",
    applicationType = ApplicationTypeDto.APPROVAL_REQUIRED,
    capacity = "40",
)

class NewEventFormTest {

    @Test
    fun `valid physical event becomes a UTC request with trimmed name`() {
        val result = validPhysical().validate(ZONE)

        val request = (result as NewEventResult.Valid).request
        assertEquals("Yapay Zeka Semineri", request.name)
        assertEquals(EventTypeDto.PHYSICAL, request.eventType)
        assertEquals("Mühendislik A-101", request.location)
        assertNull(request.onlineLink)
        assertNull(request.description)
        assertNull(request.image)
        assertEquals(40, request.capacity)
        assertEquals("2027-01-10T07:00:00Z", request.startAt)
        assertEquals("2027-01-10T09:00:00Z", request.endAt)
        assertEquals("2027-01-01T06:00:00Z", request.applicationStartAt)
        assertEquals("2027-01-05T15:00:00Z", request.applicationEndAt)
        assertEquals(ApplicationTypeDto.APPROVAL_REQUIRED, request.applicationType)
    }

    @Test
    fun `online event needs an http link and drops the location`() {
        val form = validPhysical().copy(eventType = EventTypeDto.ONLINE, location = "Salon", onlineLink = "https://meet.example.com/x")

        val request = (form.validate(ZONE) as NewEventResult.Valid).request

        assertEquals("https://meet.example.com/x", request.onlineLink)
        assertNull(request.location)
    }

    @Test
    fun `online event without a link is refused`() {
        val form = validPhysical().copy(eventType = EventTypeDto.ONLINE, onlineLink = "")

        val errors = (form.validate(ZONE) as NewEventResult.Invalid).errors

        assertEquals("Online etkinlik için bağlantı zorunlu", errors[EventField.ONLINE_LINK])
    }

    @Test
    fun `physical event without location is refused`() {
        val errors = (validPhysical().copy(location = "  ").validate(ZONE) as NewEventResult.Invalid).errors

        assertEquals("Fiziksel etkinlik için konum zorunlu", errors[EventField.LOCATION])
    }

    @Test
    fun `blank name is refused`() {
        val errors = (validPhysical().copy(name = " ").validate(ZONE) as NewEventResult.Invalid).errors

        assertEquals("Etkinlik adı zorunlu", errors[EventField.NAME])
    }

    @Test
    fun `dates must be ordered application start, application end, start, end`() {
        // Başvuru bitişi başlangıçtan sonra: sıralama bozuk.
        val form = validPhysical().copy(applicationEndAt = "11.01.2027 10:00")

        val errors = (form.validate(ZONE) as NewEventResult.Invalid).errors

        assertEquals("Başlangıç, başvuru bitişinden sonra olmalı", errors[EventField.START])
    }

    @Test
    fun `end before start is refused on the end field`() {
        val errors = (validPhysical().copy(endAt = "10.01.2027 09:00").validate(ZONE) as NewEventResult.Invalid).errors

        assertEquals("Bitiş, başlangıçtan sonra olmalı", errors[EventField.END])
    }

    @Test
    fun `malformed date is reported with the expected format hint`() {
        val errors = (validPhysical().copy(startAt = "2027-01-10").validate(ZONE) as NewEventResult.Invalid).errors

        assertEquals("Tarihi gg.aa.yyyy SS:dd biçiminde girin", errors[EventField.START])
    }

    @Test
    fun `capacity must be a positive number and may be empty`() {
        val invalid = (validPhysical().copy(capacity = "0").validate(ZONE) as NewEventResult.Invalid).errors
        assertEquals("Kapasite pozitif bir sayı olmalı", invalid[EventField.CAPACITY])

        val unlimited = (validPhysical().copy(capacity = "").validate(ZONE) as NewEventResult.Valid).request
        assertNull(unlimited.capacity)
    }

    @Test
    fun `image must be an http or https link when given`() {
        val errors = (validPhysical().copy(image = "ftp://x").validate(ZONE) as NewEventResult.Invalid).errors

        assertTrue(errors.containsKey(EventField.IMAGE))
    }

    @Test
    fun `parseEventDate reads the local display format and rejects garbage`() {
        assertEquals("2027-01-10T07:00:00Z", parseEventDate("10.01.2027 10:00", ZONE).toString())
        assertNull(parseEventDate("10/01/2027 10:00", ZONE))
    }
}
