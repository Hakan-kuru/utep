package com.hakankuru.utep_android.features.applications.ui

import com.hakankuru.utep_android.RoutingDispatcher
import com.hakankuru.utep_android.awaitState
import com.hakankuru.utep_android.features.applications.data.ApplicationsApi
import com.hakankuru.utep_android.features.applications.data.ApplicationsRepository
import com.hakankuru.utep_android.features.applications.data.MyApplicationDto
import com.hakankuru.utep_android.features.events.data.EventStatusDto
import com.hakankuru.utep_android.features.events.data.MyApplicationStatusDto
import com.hakankuru.utep_android.jsonResponse
import com.hakankuru.utep_android.retrofit
import com.hakankuru.utep_android.testJson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

// Backend yanıtı: en yeni başvuru önce; geri çekilmiş başvuru da listede kalır.
private const val LIST = """
[
  {"id":"a2","eventId":"e2","userId":"u1","status":"WITHDRAWN","appliedAt":"2027-01-03T00:00:00.000Z",
   "rejectionReason":null,"event":{"id":"e2","name":"Kariyer Günü","startAt":"2027-01-20T09:00:00.000Z",
   "endAt":"2027-01-20T17:00:00.000Z","status":"PUBLISHED"}},
  {"id":"a1","eventId":"e1","userId":"u1","status":"ACCEPTED","appliedAt":"2027-01-02T00:00:00.000Z",
   "rejectionReason":null,"event":{"id":"e1","name":"Hackathon","startAt":"2027-01-10T10:00:00.000Z",
   "endAt":"2027-01-10T12:00:00.000Z","status":"COMPLETED"}}
]
"""

class MyApplicationsViewModelTest {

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

    private fun viewModel(vararg routes: Pair<String, MockResponse>): MyApplicationsViewModel {
        server.dispatcher = RoutingDispatcher(mapOf(*routes))
        return MyApplicationsViewModel(ApplicationsRepository(server.retrofit().create(ApplicationsApi::class.java)))
    }

    @Test
    fun `loads every application including withdrawn ones with event summaries`() = runBlocking {
        val vm = viewModel("GET /me/applications" to jsonResponse(LIST))

        val state = awaitState(vm.state) { it.applications.isNotEmpty() }

        assertEquals(listOf("a2", "a1"), state.applications.map { it.id })
        assertEquals(MyApplicationStatusDto.WITHDRAWN, state.applications[0].status)
        assertEquals("Hackathon", state.applications[1].event?.name)
        assertEquals(EventStatusDto.COMPLETED, state.applications[1].event?.status)
        assertNull(state.errorMessage)
    }

    @Test
    fun `an empty list is kept as loaded without an error`() = runBlocking {
        val vm = viewModel("GET /me/applications" to jsonResponse("[]"))

        val state = awaitState(vm.state) { !it.isLoading }

        assertEquals(emptyList<String>(), state.applications.map { it.id })
        assertNull(state.errorMessage)
    }

    @Test
    fun `a server failure shows the generic load message`() = runBlocking {
        val vm = viewModel("GET /me/applications" to jsonResponse("{}", code = 500))

        val state = awaitState(vm.state) { it.errorMessage != null }

        assertEquals("Başvurularınız yüklenemedi. Lütfen tekrar deneyin", state.errorMessage)
        assertEquals(false, state.isLoading)
    }

    @Test
    fun `unknown fields in the response are ignored`() = runBlocking {
        val decoded = testJson.decodeFromString<List<MyApplicationDto>>(
            """[{"id":"a1","eventId":"e1","userId":"u1","status":"PENDING","appliedAt":"x","extra":1}]""",
        )

        assertEquals(MyApplicationStatusDto.PENDING, decoded[0].status)
        assertNull(decoded[0].event)
    }
}
