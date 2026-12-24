package com.hakankuru.utep_android.features.auth.ui

import com.hakankuru.utep_android.AUTH_BODY
import com.hakankuru.utep_android.UNIVERSITIES_BODY
import com.hakankuru.utep_android.awaitState
import com.hakankuru.utep_android.jsonResponse
import com.hakankuru.utep_android.retrofit
import com.hakankuru.utep_android.RoutingDispatcher
import com.hakankuru.utep_android.sessionStore
import com.hakankuru.utep_android.features.auth.data.AuthApi
import com.hakankuru.utep_android.features.auth.data.AuthRepository
import com.hakankuru.utep_android.features.universities.data.UniversityApi
import com.hakankuru.utep_android.features.universities.data.UniversityRepository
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

class LoginViewModelTest {

    private lateinit var server: MockWebServer
    private lateinit var store: com.hakankuru.utep_android.core.session.SessionStore

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        server = MockWebServer()
        server.start()
        store = sessionStore()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        server.shutdown()
    }

    private fun viewModel(routes: Map<String, MockResponse>): LoginViewModel {
        server.dispatcher = RoutingDispatcher(
            mapOf("GET /universities" to jsonResponse(UNIVERSITIES_BODY)) + routes
        )
        val retrofit = server.retrofit()
        return LoginViewModel(
            repository = AuthRepository(retrofit.create(AuthApi::class.java)),
            universityRepository = UniversityRepository(retrofit.create(UniversityApi::class.java)),
            sessionStore = store,
        )
    }

    @Test
    fun `universities are loaded on creation`() = runBlocking {
        val vm = viewModel(emptyMap())

        val state = awaitState(vm.state) { it.universities.isNotEmpty() }

        assertEquals("uni", state.universities.single().id)
    }

    @Test
    fun `successful login saves the session and trims the student number`() = runBlocking {
        val vm = viewModel(mapOf("POST /auth/login" to jsonResponse(AUTH_BODY)))
        awaitState(vm.state) { it.universities.isNotEmpty() }

        vm.onUniversityChanged("uni")
        vm.onStudentNumberChanged("  S1  ")
        vm.onPasswordChanged("secret123")
        vm.submit()

        awaitState(store.session) { it != null }
        assertEquals("access-1", store.current()?.accessToken)
        assertEquals("refresh-1", store.current()?.refreshToken)
    }

    @Test
    fun `login sends the trimmed student number to the server`() = runBlocking {
        val vm = viewModel(mapOf("POST /auth/login" to jsonResponse(AUTH_BODY)))
        awaitState(vm.state) { it.universities.isNotEmpty() }

        vm.onUniversityChanged("uni")
        vm.onStudentNumberChanged("  S1  ")
        vm.onPasswordChanged("secret123")
        vm.submit()
        awaitState(store.session) { it != null }

        // İlk istek /universities; login isteği ikincisi.
        server.takeRequest()
        val login = server.takeRequest()
        val body = login.body.readUtf8()
        assertEquals("/auth/login", login.path)
        assertTrue("Gövde: $body", body.contains("\"studentNumber\":\"S1\""))
    }

    @Test
    fun `wrong credentials show a message and do not save a session`() = runBlocking {
        val vm = viewModel(mapOf("POST /auth/login" to jsonResponse("{}", code = 401)))
        awaitState(vm.state) { it.universities.isNotEmpty() }

        vm.onUniversityChanged("uni")
        vm.onStudentNumberChanged("S1")
        vm.onPasswordChanged("wrong123")
        vm.submit()

        val state = awaitState(vm.state) { it.errorMessage != null }
        assertEquals("Üniversite, öğrenci numarası veya şifre hatalı", state.errorMessage)
        assertFalse(state.isLoading)
        assertNull(store.current())
    }

    @Test
    fun `submit does nothing when a required field is missing`() = runBlocking {
        val vm = viewModel(emptyMap())
        awaitState(vm.state) { it.universities.isNotEmpty() }

        vm.onStudentNumberChanged("S1")
        vm.onPasswordChanged("secret123")
        vm.submit()

        // Yalnızca /universities isteği yapılmış olmalı; login isteği yok.
        assertEquals("/universities", server.takeRequest().path)
        assertNull(server.takeRequest(500, TimeUnit.MILLISECONDS))
        assertFalse(vm.state.value.isLoading)
    }

    @Test
    fun `editing a field clears the previous error`() = runBlocking {
        val vm = viewModel(mapOf("POST /auth/login" to jsonResponse("{}", code = 401)))
        awaitState(vm.state) { it.universities.isNotEmpty() }
        vm.onUniversityChanged("uni")
        vm.onStudentNumberChanged("S1")
        vm.onPasswordChanged("wrong123")
        vm.submit()
        awaitState(vm.state) { it.errorMessage != null }

        vm.onPasswordChanged("secret123")

        assertNull(vm.state.value.errorMessage)
    }
}
