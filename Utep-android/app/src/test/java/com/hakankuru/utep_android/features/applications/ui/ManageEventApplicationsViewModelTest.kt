package com.hakankuru.utep_android.features.applications.ui

import androidx.lifecycle.SavedStateHandle
import com.hakankuru.utep_android.RoutingDispatcher
import com.hakankuru.utep_android.awaitState
import com.hakankuru.utep_android.features.applications.data.ManagerApplicationsApi
import com.hakankuru.utep_android.features.applications.data.ManagerApplicationsRepository
import com.hakankuru.utep_android.features.events.data.EventsApi
import com.hakankuru.utep_android.features.events.data.EventsRepository
import com.hakankuru.utep_android.features.events.data.MyApplicationStatusDto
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
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import java.util.concurrent.TimeUnit

private const val EVENT = """
{
  "id": "e1", "clubId": "c1", "name": "Hackathon", "eventType": "PHYSICAL",
  "startAt": "2027-01-10T10:00:00.000Z", "endAt": "2027-01-10T12:00:00.000Z",
  "location": "Salon A", "applicationStartAt": "2027-01-01T00:00:00.000Z",
  "applicationEndAt": "2027-01-09T00:00:00.000Z", "applicationType": "APPROVAL_REQUIRED",
  "capacity": 40, "status": "PUBLISHED",
  "createdAt": "2026-12-01T00:00:00.000Z", "updatedAt": "2026-12-01T00:00:00.000Z"
}
"""

private const val APPLICATIONS = """
[{"id":"a1","eventId":"e1","status":"PENDING","appliedAt":"2027-01-02T00:00:00.000Z",
  "user":{"id":"u1","firstName":"Ali","lastName":"Veli","email":"ali@example.com","studentNumber":"S1"}}]
"""

private const val DECIDED = """
{"id":"a1","eventId":"e1","userId":"u1","status":"ACCEPTED","appliedAt":"2027-01-02T00:00:00.000Z","rejectionReason":null}
"""

class ManageEventApplicationsViewModelTest {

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

    private fun viewModel(vararg routes: Pair<String, MockResponse>): ManageEventApplicationsViewModel {
        server.dispatcher = RoutingDispatcher(mapOf(*routes))
        val retrofit = server.retrofit()
        return ManageEventApplicationsViewModel(
            SavedStateHandle(mapOf("eventId" to "e1")),
            EventsRepository(retrofit.create(EventsApi::class.java)),
            ManagerApplicationsRepository(retrofit.create(ManagerApplicationsApi::class.java)),
        )
    }

    // İlk yükleme isteklerini atlayıp belirtilen isteğin geldiğini doğrular.
    private fun awaitRequest(method: String, path: String): RecordedRequest {
        repeat(10) {
            val request = server.takeRequest(5, TimeUnit.SECONDS) ?: error("request not received")
            if (request.method == method && request.path == path) return request
        }
        error("$method $path not received")
    }

    @Test
    fun `loads the event and its applicants with the applicant identity`() = runBlocking {
        val vm = viewModel(
            "GET /events/e1" to jsonResponse(EVENT),
            "GET /events/e1/applications" to jsonResponse(APPLICATIONS),
        )

        val state = awaitState(vm.state) { it.applications.isNotEmpty() }

        assertEquals("Hackathon", state.event?.name)
        assertEquals("Ali Veli", state.applications[0].user?.let { "${it.firstName} ${it.lastName}" })
        assertEquals(MyApplicationStatusDto.PENDING, state.applications[0].status)
        assertNull(state.errorMessage)
    }

    @Test
    fun `accept posts the decision and reloads the list`() = runBlocking {
        val vm = viewModel(
            "GET /events/e1" to jsonResponse(EVENT),
            "GET /events/e1/applications" to jsonResponse(APPLICATIONS),
            "POST /applications/a1/accept" to jsonResponse(DECIDED),
        )
        awaitState(vm.state) { it.applications.isNotEmpty() }

        vm.accept("a1")

        awaitRequest("POST", "/applications/a1/accept")
        val state = awaitState(vm.state) { it.actingOn == null }
        assertNull(state.actionMessage)
    }

    @Test
    fun `reject sends an empty body when no reason is given`() = runBlocking {
        val vm = viewModel(
            "GET /events/e1" to jsonResponse(EVENT),
            "GET /events/e1/applications" to jsonResponse(APPLICATIONS),
            "POST /applications/a1/reject" to jsonResponse(DECIDED),
        )
        awaitState(vm.state) { it.applications.isNotEmpty() }

        vm.reject("a1")

        val request = awaitRequest("POST", "/applications/a1/reject")
        assertEquals("{}", request.body.readUtf8())
    }

    @Test
    fun `a refused decision shows the conflict message`() = runBlocking {
        val vm = viewModel(
            "GET /events/e1" to jsonResponse(EVENT),
            "GET /events/e1/applications" to jsonResponse(APPLICATIONS),
            "POST /applications/a1/accept" to jsonResponse("""{"message":"full"}""", 409),
        )
        awaitState(vm.state) { it.applications.isNotEmpty() }

        vm.accept("a1")

        val state = awaitState(vm.state) { it.actionMessage != null }
        assertEquals(
            "Bu karar şu an uygulanamıyor. Kontenjanı ve başvuru durumunu kontrol edin",
            state.actionMessage,
        )
        assertEquals(null, state.actingOn)
    }
}
