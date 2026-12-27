package com.hakankuru.utep_android.features.events.ui

import androidx.lifecycle.SavedStateHandle
import com.hakankuru.utep_android.RoutingDispatcher
import com.hakankuru.utep_android.features.applications.data.ApplicationsApi
import com.hakankuru.utep_android.features.applications.data.ApplicationsRepository
import com.hakankuru.utep_android.awaitState
import com.hakankuru.utep_android.features.events.data.EventsApi
import com.hakankuru.utep_android.features.events.data.EventsRepository
import com.hakankuru.utep_android.features.events.data.EventTypeDto
import com.hakankuru.utep_android.features.events.data.formatEventDate
import com.hakankuru.utep_android.jsonResponse
import com.hakankuru.utep_android.retrofit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import java.time.ZoneId

private const val EVENT = """
{
  "id": "e1", "clubId": "c1", "name": "Hackathon", "description": null,
  "eventType": "PHYSICAL", "startAt": "2027-01-10T10:00:00.000Z", "endAt": "2027-01-10T12:00:00.000Z",
  "location": "Salon A", "onlineLink": null,
  "applicationStartAt": "2027-01-01T00:00:00.000Z", "applicationEndAt": "2027-01-09T00:00:00.000Z",
  "applicationType": "PUBLIC", "capacity": 40, "status": "PUBLISHED",
  "createdAt": "2026-12-01T00:00:00.000Z", "updatedAt": "2026-12-01T00:00:00.000Z",
  "applicationStatus": "ACCEPTED", "attendanceStatus": null
}
"""

class EventDateFormatTest {
    @Test
    fun `formats the instant in the given zone`() {
        assertEquals("10.01.2027 13:00", formatEventDate("2027-01-10T10:00:00.000Z", ZoneId.of("Europe/Istanbul")))
    }

    @Test
    fun `returns the raw value when it is not an instant`() {
        assertEquals("yarın", formatEventDate("yarın"))
    }
}

class EventsViewModelTest {

    private lateinit var server: MockWebServer

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        server = MockWebServer()
        server.start()
    }

    @After
    fun tearDown() {
        server.shutdown()
        Dispatchers.resetMain()
    }

    private fun repository(vararg routes: Pair<String, MockResponse>): EventsRepository {
        server.dispatcher = RoutingDispatcher(mapOf(*routes))
        return EventsRepository(server.retrofit().create(EventsApi::class.java))
    }

    @Test
    fun `list loads upcoming events`() = runBlocking {
        val vm = EventsListViewModel(
            repository("GET /events?upcoming=true&limit=50" to jsonResponse("[$EVENT]")),
        )

        val state = awaitState(vm.state) { it.events.isNotEmpty() }

        assertEquals("Hackathon", state.events[0].name)
        assertEquals(EventTypeDto.PHYSICAL, state.events[0].eventType)
        assertNull(state.errorMessage)
    }

    @Test
    fun `detail loads the event with the viewer's own status`() = runBlocking {
        val vm = EventDetailViewModel(
            SavedStateHandle(mapOf("eventId" to "e1")),
            repository("GET /events/e1" to jsonResponse(EVENT)),
            ApplicationsRepository(server.retrofit().create(ApplicationsApi::class.java)),
        )

        val state = awaitState(vm.state) { it.event != null }

        assertEquals("Salon A", state.event?.location)
        assertNotNull(state.event?.applicationStatus)
    }

    @Test
    fun `detail reports a missing event`() = runBlocking {
        val vm = EventDetailViewModel(
            SavedStateHandle(mapOf("eventId" to "missing")),
            repository("GET /events/missing" to jsonResponse("{}", code = 404)),
            ApplicationsRepository(server.retrofit().create(ApplicationsApi::class.java)),
        )

        val state = awaitState(vm.state) { it.errorMessage != null }

        assertEquals("Etkinlik bulunamadı", state.errorMessage)
    }
}
