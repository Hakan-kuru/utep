package com.hakankuru.utep_android.features.events.ui

import androidx.lifecycle.SavedStateHandle
import com.hakankuru.utep_android.RoutingDispatcher
import com.hakankuru.utep_android.awaitState
import com.hakankuru.utep_android.features.events.data.EventsApi
import com.hakankuru.utep_android.features.events.data.EventsRepository
import com.hakankuru.utep_android.features.events.data.EventTypeDto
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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.concurrent.TimeUnit

private const val CLUB_ID = "11111111-1111-1111-1111-111111111111"

private const val CREATED = """
{"id":"e1","clubId":"$CLUB_ID","name":"Seminer","eventType":"PHYSICAL","startAt":"2027-01-10T07:00:00.000Z",
 "endAt":"2027-01-10T09:00:00.000Z","location":"A-101","applicationStartAt":"2027-01-01T06:00:00.000Z",
 "applicationEndAt":"2027-01-05T15:00:00.000Z","applicationType":"PUBLIC","status":"PUBLISHED",
 "createdAt":"2026-12-25T00:00:00.000Z","updatedAt":"2026-12-25T00:00:00.000Z"}
"""

private fun filledForm() = NewEventForm(
    name = "Seminer",
    location = "A-101",
    startAt = "10.01.2027 10:00",
    endAt = "10.01.2027 12:00",
    applicationStartAt = "01.01.2027 09:00",
    applicationEndAt = "05.01.2027 18:00",
)

class NewEventViewModelTest {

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

    private fun viewModel(vararg routes: Pair<String, MockResponse>): NewEventViewModel {
        server.dispatcher = RoutingDispatcher(mapOf(*routes))
        val repository = EventsRepository(server.retrofit().create(EventsApi::class.java))
        return NewEventViewModel(SavedStateHandle(mapOf("clubId" to CLUB_ID)), repository)
    }

    @Test
    fun `invalid form is refused without a request and shows field errors`() = runBlocking {
        val vm = viewModel()
        vm.edit { it.copy(name = "") }

        vm.submit()

        assertEquals("Etkinlik adı zorunlu", vm.state.value.errors[EventField.NAME])
        assertNull(server.takeRequest(300, TimeUnit.MILLISECONDS))
    }

    @Test
    fun `valid form posts to the club and marks the state published`() = runBlocking {
        val vm = viewModel("POST /clubs/$CLUB_ID/events" to jsonResponse(CREATED, 201))
        vm.edit { filledForm() }

        vm.submit()
        awaitState(vm.state) { it.published }

        val request = server.takeRequest(5, TimeUnit.SECONDS)!!
        assertEquals("POST", request.method)
        assertEquals("/clubs/$CLUB_ID/events", request.path)
        val body = request.body.readUtf8()
        assertTrue(body.contains("\"eventType\":\"PHYSICAL\""))
        assertTrue(body.contains("\"location\":\"A-101\""))
        // Boş opsiyonel alanlar gövdeye yazılmaz; backend null'ı kabul etmez.
        assertFalse(body.contains("\"image\""))
        assertFalse(body.contains("\"capacity\""))
        assertFalse(body.contains("\"onlineLink\""))
        assertEquals(EventTypeDto.PHYSICAL, vm.state.value.form.eventType)
    }

    @Test
    fun `forbidden response shows the permission message and stays unpublished`() = runBlocking {
        val vm = viewModel("POST /clubs/$CLUB_ID/events" to jsonResponse("""{"message":"x"}""", 403))
        vm.edit { filledForm() }

        vm.submit()
        val state = awaitState(vm.state) { it.errorMessage != null }

        assertEquals("Bu kulüpte etkinlik yayınlama yetkiniz yok", state.errorMessage)
        assertFalse(state.published)
        assertFalse(state.isSubmitting)
    }
}
