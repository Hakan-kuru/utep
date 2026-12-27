package com.hakankuru.utep_android.features.events.ui

import androidx.lifecycle.SavedStateHandle
import com.hakankuru.utep_android.RoutingDispatcher
import com.hakankuru.utep_android.awaitState
import com.hakankuru.utep_android.features.applications.data.ApplicationsApi
import com.hakankuru.utep_android.features.applications.data.ApplicationsRepository
import com.hakankuru.utep_android.features.events.data.EventsApi
import com.hakankuru.utep_android.features.events.data.EventsRepository
import com.hakankuru.utep_android.jsonResponse
import com.hakankuru.utep_android.retrofit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import java.util.concurrent.TimeUnit

private const val DETAIL = """
{
  "id": "e1", "clubId": "c1", "name": "Hackathon", "description": null,
  "eventType": "PHYSICAL", "startAt": "2027-01-10T10:00:00.000Z", "endAt": "2027-01-10T12:00:00.000Z",
  "location": "Salon A", "onlineLink": null,
  "applicationStartAt": "2027-01-01T00:00:00.000Z", "applicationEndAt": "2027-01-09T00:00:00.000Z",
  "applicationType": "PUBLIC", "capacity": 40, "status": "PUBLISHED",
  "createdAt": "2026-12-01T00:00:00.000Z", "updatedAt": "2026-12-01T00:00:00.000Z",
  "applicationStatus": null, "attendanceStatus": null
}
"""

private const val APPLICATION = """
{"id":"a1","eventId":"e1","userId":"u1","status":"ACCEPTED","appliedAt":"2027-01-02T00:00:00.000Z","rejectionReason":null}
"""

class EventDetailApplicationTest {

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

    private fun viewModel(vararg routes: Pair<String, MockResponse>): EventDetailViewModel {
        server.dispatcher = RoutingDispatcher(mapOf(*routes))
        val retrofit = server.retrofit()
        return EventDetailViewModel(
            SavedStateHandle(mapOf("eventId" to "e1")),
            EventsRepository(retrofit.create(EventsApi::class.java)),
            ApplicationsRepository(retrofit.create(ApplicationsApi::class.java)),
        )
    }

    // Belirtilen isteğin sunucuya ulaştığını doğrular; önceki istekler (ilk yükleme) atlanır.
    private fun awaitRequest(method: String, path: String): RecordedRequest {
        repeat(10) {
            val request = server.takeRequest(5, TimeUnit.SECONDS) ?: error("request not received")
            if (request.method == method && request.path == path) return request
        }
        error("$method $path not received")
    }

    @Test
    fun `apply posts the application and reloads the event`() = runBlocking {
        val vm = viewModel(
            "GET /events/e1" to jsonResponse(DETAIL),
            "POST /events/e1/applications" to jsonResponse(APPLICATION, 201),
        )
        awaitState(vm.state) { it.event != null }

        vm.apply()

        awaitRequest("POST", "/events/e1/applications")
        val state = awaitState(vm.state) { !it.isActing }
        assertNull(state.actionMessage)
        assertNotNull(state.event)
    }

    @Test
    fun `withdraw posts to the withdraw endpoint`() = runBlocking {
        val vm = viewModel(
            "GET /events/e1" to jsonResponse(DETAIL),
            "POST /events/e1/application/withdraw" to jsonResponse(
                APPLICATION.replace("ACCEPTED", "WITHDRAWN"),
            ),
        )
        awaitState(vm.state) { it.event != null }

        vm.withdraw()

        awaitRequest("POST", "/events/e1/application/withdraw")
        val state = awaitState(vm.state) { !it.isActing }
        assertNull(state.actionMessage)
    }

    @Test
    fun `a conflict from the server is shown as an action message`() = runBlocking {
        val vm = viewModel(
            "GET /events/e1" to jsonResponse(DETAIL),
            "POST /events/e1/applications" to jsonResponse("""{"message":"closed"}""", 409),
        )
        awaitState(vm.state) { it.event != null }

        vm.apply()

        val state = awaitState(vm.state) { it.actionMessage != null }
        assertEquals(false, state.isActing)
        assertEquals(
            "Bu işlem şu an yapılamıyor. Başvuru penceresini ve mevcut başvurunuzu kontrol edin",
            state.actionMessage,
        )
    }
}
