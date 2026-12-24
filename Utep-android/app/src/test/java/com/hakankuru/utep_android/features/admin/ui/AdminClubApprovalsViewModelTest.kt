package com.hakankuru.utep_android.features.admin.ui

import com.hakankuru.utep_android.RoutingDispatcher
import com.hakankuru.utep_android.awaitState
import com.hakankuru.utep_android.features.admin.data.AdminApi
import com.hakankuru.utep_android.features.admin.data.AdminClubApplicationRepository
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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

private const val PENDING_LIST = """
[
  {
    "id": "club-1",
    "name": "Satranç Kulübü",
    "description": "Haftalık turnuvalar",
    "status": "PENDING",
    "universityId": "uni",
    "applicantId": "u1",
    "representativeId": "u1",
    "createdAt": "2026-01-01T00:00:00.000Z",
    "representative": { "id": "u1", "firstName": "Ali", "lastName": "Veli" }
  },
  {
    "id": "club-2",
    "name": "Fotoğraf Kulübü",
    "description": null,
    "status": "PENDING",
    "universityId": "uni",
    "applicantId": "u2",
    "representativeId": "u2",
    "createdAt": "2026-01-02T00:00:00.000Z",
    "representative": { "id": "u2", "firstName": "Ayşe", "lastName": "Yılmaz" }
  }
]
"""

class AdminClubApprovalsViewModelTest {

    private lateinit var server: MockWebServer

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        server = MockWebServer()
        server.start()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        server.shutdown()
    }

    private fun viewModel(vararg routes: Pair<String, MockResponse>): AdminClubApprovalsViewModel {
        server.dispatcher = RoutingDispatcher(routes.toMap())
        return AdminClubApprovalsViewModel(
            AdminClubApplicationRepository(server.retrofit().create(AdminApi::class.java))
        )
    }

    @Test
    fun `loads only pending clubs`() = runBlocking {
        val vm = viewModel("GET /admin/club-applications?status=PENDING" to jsonResponse(PENDING_LIST))

        val state = awaitState(vm.state) { it.clubs.isNotEmpty() }

        assertEquals(listOf("Satranç Kulübü", "Fotoğraf Kulübü"), state.clubs.map { it.name })
        assertEquals("Ali Veli", state.clubs.first().representative.let { "${it.firstName} ${it.lastName}" })
    }

    @Test
    fun `approve removes the club from the list and reports success`() = runBlocking {
        val vm = viewModel(
            "GET /admin/club-applications?status=PENDING" to jsonResponse(PENDING_LIST),
            "POST /admin/club-applications/club-1/approve" to jsonResponse("""{"id":"club-1","status":"APPROVED"}"""),
        )
        awaitState(vm.state) { it.clubs.size == 2 }

        vm.approve("club-1")

        val state = awaitState(vm.state) { it.busyClubId == null && it.infoMessage != null }
        assertEquals("Kulüp onaylandı", state.infoMessage)
        assertEquals(listOf("club-2"), state.clubs.map { it.id })
    }

    @Test
    fun `reject removes the club and reports success`() = runBlocking {
        val vm = viewModel(
            "GET /admin/club-applications?status=PENDING" to jsonResponse(PENDING_LIST),
            "POST /admin/club-applications/club-2/reject" to jsonResponse("""{"id":"club-2","status":"REJECTED"}"""),
        )
        awaitState(vm.state) { it.clubs.size == 2 }

        vm.reject("club-2")

        val state = awaitState(vm.state) { it.infoMessage != null }
        assertEquals("Kulüp reddedildi", state.infoMessage)
        assertEquals(listOf("club-1"), state.clubs.map { it.id })
    }

    @Test
    fun `conflict shows a message and reloads the list`() = runBlocking {
        val vm = viewModel(
            "GET /admin/club-applications?status=PENDING" to jsonResponse(PENDING_LIST),
            "POST /admin/club-applications/club-1/approve" to jsonResponse("{}", code = 409),
        )
        awaitState(vm.state) { it.clubs.size == 2 }

        vm.approve("club-1")

        val state = awaitState(vm.state) { it.errorMessage != null }
        assertEquals("Kulüp artık beklemede değil. Liste yenileniyor", state.errorMessage)
        assertTrue(state.busyClubId == null)
        // İstekler: ilk GET, approve POST, sonra liste yenileme GET'i.
        server.takeRequest()
        server.takeRequest()
        assertEquals("/admin/club-applications?status=PENDING", server.takeRequest().path)
    }
}
