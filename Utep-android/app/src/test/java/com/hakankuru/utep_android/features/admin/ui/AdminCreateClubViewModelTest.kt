package com.hakankuru.utep_android.features.admin.ui

import com.hakankuru.utep_android.RoutingDispatcher
import com.hakankuru.utep_android.awaitState
import com.hakankuru.utep_android.features.admin.data.AdminApi
import com.hakankuru.utep_android.features.admin.data.AdminClubCreationRepository
import com.hakankuru.utep_android.features.admin.data.AdminUserDto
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
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.concurrent.TimeUnit

private const val USERS = """
[{"id":"u9","firstName":"Zeynep","lastName":"Aydın","studentNumber":"S9","universityId":"uni"}]
"""

private const val CREATED = """
{"id":"c1","name":"Yeni Kulüp","description":null,"status":"APPROVED","universityId":"uni",
 "representativeId":"u9","createdAt":"2026-01-01T00:00:00.000Z"}
"""

class AdminCreateClubViewModelTest {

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

    private fun viewModel(vararg routes: Pair<String, MockResponse>): AdminCreateClubViewModel {
        server.dispatcher = RoutingDispatcher(mapOf(*routes))
        val api = server.retrofit().create(AdminApi::class.java)
        return AdminCreateClubViewModel(AdminClubCreationRepository(api))
    }

    @Test
    fun `submitting without a president is refused without a request`() = runBlocking {
        val vm = viewModel()
        vm.onNameChanged("Yazılım Kulübü")

        vm.submit()

        assertEquals("Başkan olacak kullanıcıyı seçin", vm.state.value.presidentError)
        assertNull(server.takeRequest(300, TimeUnit.MILLISECONDS))
    }

    @Test
    fun `a short name is refused without a request`() = runBlocking {
        val vm = viewModel()
        vm.onNameChanged("A")

        vm.submit()

        assertEquals("Kulüp adı en az 2 karakter olmalı", vm.state.value.nameError)
        assertNull(server.takeRequest(300, TimeUnit.MILLISECONDS))
    }

    @Test
    fun `search shorter than two characters is refused`() = runBlocking {
        val vm = viewModel()
        vm.onQueryChanged("z")

        vm.search()

        assertEquals("Aramak için en az 2 karakter girin", vm.state.value.errorMessage)
        assertNull(server.takeRequest(300, TimeUnit.MILLISECONDS))
    }

    @Test
    fun `search shows matching users and a selected president is posted with the club`() = runBlocking {
        val vm = viewModel(
            "GET /admin/users?q=Zey" to jsonResponse(USERS),
            "POST /admin/clubs" to jsonResponse(CREATED, code = 201),
        )
        vm.onQueryChanged("Zey")
        vm.search()
        val found = awaitState(vm.state) { it.results.isNotEmpty() }
        val president: AdminUserDto = found.results[0]
        vm.selectPresident(president)

        vm.onNameChanged("  Yeni Kulüp  ")
        vm.submit()

        val done = awaitState(vm.state) { it.createdName != null }
        assertEquals("Yeni Kulüp", done.createdName)

        var request = server.takeRequest(5, TimeUnit.SECONDS)
        while (request != null && request.path != "/admin/clubs") {
            request = server.takeRequest(5, TimeUnit.SECONDS)
        }
        val body = checkNotNull(request).body.readUtf8()
        assertTrue(body.contains("\"presidentId\":\"u9\""))
        assertTrue(body.contains("\"name\":\"Yeni Kulüp\""))
    }
}
