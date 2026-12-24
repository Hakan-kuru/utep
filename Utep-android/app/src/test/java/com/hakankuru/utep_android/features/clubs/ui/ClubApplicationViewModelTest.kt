package com.hakankuru.utep_android.features.clubs.ui

import com.hakankuru.utep_android.RoutingDispatcher
import com.hakankuru.utep_android.awaitState
import com.hakankuru.utep_android.features.clubs.data.ClubApplicationRepository
import com.hakankuru.utep_android.features.clubs.data.ClubApplicationsApi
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
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.concurrent.TimeUnit

private const val CLUB_BODY = """
{
  "id": "club-1",
  "name": "Yazılım Kulübü",
  "description": null,
  "status": "PENDING",
  "universityId": "uni",
  "applicantId": "u1",
  "representativeId": "u1",
  "createdAt": "2026-01-01T00:00:00.000Z"
}
"""

class ClubApplicationViewModelTest {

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

    private fun viewModel(vararg routes: Pair<String, MockResponse>): ClubApplicationViewModel {
        server.dispatcher = RoutingDispatcher(routes.toMap())
        return ClubApplicationViewModel(ClubApplicationRepository(server.retrofit().create(ClubApplicationsApi::class.java)))
    }

    @Test
    fun `short name is rejected without calling the server`() = runBlocking {
        val vm = viewModel()

        vm.onNameChanged(" A ")
        vm.submit()

        assertEquals("Kulüp adı en az 2 karakter olmalı", vm.state.value.nameError)
        assertNull(server.takeRequest(300, TimeUnit.MILLISECONDS))
    }

    @Test
    fun `description longer than 2000 characters is rejected`() = runBlocking {
        val vm = viewModel()

        vm.onNameChanged("Yazılım")
        vm.onDescriptionChanged("a".repeat(2001))
        vm.submit()

        assertEquals("Açıklama en fazla 2000 karakter olabilir", vm.state.value.descriptionError)
        assertNull(server.takeRequest(300, TimeUnit.MILLISECONDS))
    }

    @Test
    fun `valid application sends trimmed name and omits empty description`() = runBlocking {
        val vm = viewModel("POST /club-applications" to jsonResponse(CLUB_BODY, code = 201))

        vm.onNameChanged("  Yazılım Kulübü  ")
        vm.onDescriptionChanged("   ")
        vm.submit()

        val state = awaitState(vm.state) { it.submitted }
        assertFalse(state.isLoading)
        val request = server.takeRequest()
        val body = request.body.readUtf8()
        assertEquals("/club-applications", request.path)
        assertTrue("Gövde: $body", body.contains("\"name\":\"Yazılım Kulübü\""))
        // Boş açıklama gönderilmez; backend null kabul etmez.
        assertFalse("Gövde: $body", body.contains("description"))
        assertNull(state.errorMessage)
    }

    @Test
    fun `description is sent when provided`() = runBlocking {
        val vm = viewModel("POST /club-applications" to jsonResponse(CLUB_BODY, code = 201))

        vm.onNameChanged("Yazılım Kulübü")
        vm.onDescriptionChanged("Haftalık kodlama buluşmaları")
        vm.submit()
        awaitState(vm.state) { it.submitted }

        val body = server.takeRequest().body.readUtf8()
        assertTrue("Gövde: $body", body.contains("\"description\":\"Haftalık kodlama buluşmaları\""))
    }

    @Test
    fun `server validation error is shown and the form stays editable`() = runBlocking {
        val vm = viewModel("POST /club-applications" to jsonResponse("{}", code = 400))

        vm.onNameChanged("Yazılım Kulübü")
        vm.submit()

        val state = awaitState(vm.state) { it.errorMessage != null }
        assertNotNull(state.errorMessage)
        assertFalse(state.submitted)
        assertTrue(state.canSubmit)
    }
}
