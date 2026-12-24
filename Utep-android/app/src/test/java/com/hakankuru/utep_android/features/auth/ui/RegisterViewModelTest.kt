package com.hakankuru.utep_android.features.auth.ui

import com.hakankuru.utep_android.AUTH_BODY
import com.hakankuru.utep_android.RoutingDispatcher
import com.hakankuru.utep_android.UNIVERSITIES_BODY
import com.hakankuru.utep_android.UNIVERSITY_TREE_BODY
import com.hakankuru.utep_android.awaitState
import com.hakankuru.utep_android.core.session.SessionStore
import com.hakankuru.utep_android.features.auth.data.AuthApi
import com.hakankuru.utep_android.features.auth.data.AuthRepository
import com.hakankuru.utep_android.features.universities.data.UniversityApi
import com.hakankuru.utep_android.features.universities.data.UniversityRepository
import com.hakankuru.utep_android.jsonResponse
import com.hakankuru.utep_android.retrofit
import com.hakankuru.utep_android.sessionStore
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

class RegisterViewModelTest {

    private lateinit var server: MockWebServer
    private lateinit var store: SessionStore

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

    private fun viewModel(extraRoutes: Map<String, MockResponse> = emptyMap()): RegisterViewModel {
        server.dispatcher = RoutingDispatcher(
            mapOf(
                "GET /universities" to jsonResponse(UNIVERSITIES_BODY),
                "GET /universities/uni" to jsonResponse(UNIVERSITY_TREE_BODY),
            ) + extraRoutes
        )
        val retrofit = server.retrofit()
        return RegisterViewModel(
            repository = AuthRepository(retrofit.create(AuthApi::class.java)),
            universityRepository = UniversityRepository(retrofit.create(UniversityApi::class.java)),
            sessionStore = store,
        )
    }

    private fun RegisterViewModel.fillValidForm() {
        onEmailChanged("Ali@Example.com")
        onPasswordChanged("secret123")
        onFirstNameChanged("Ali")
        onLastNameChanged("Veli")
        onStudentNumberChanged("S1")
        onUniversityChanged("uni")
        onDepartmentChanged("dep")
    }

    @Test
    fun `empty form shows field errors and sends no register request`() = runBlocking {
        val vm = viewModel()
        awaitState(vm.state) { it.universities.isNotEmpty() }

        vm.submit()

        val errors = vm.state.value.fieldErrors
        assertTrue(errors.containsKey(RegisterUiState.Field.EMAIL))
        assertTrue(errors.containsKey(RegisterUiState.Field.PASSWORD))
        assertTrue(errors.containsKey(RegisterUiState.Field.UNIVERSITY))
        assertTrue(errors.containsKey(RegisterUiState.Field.DEPARTMENT))
        assertFalse(vm.state.value.isLoading)
        // Yalnızca /universities isteği yapılmış olmalı.
        assertEquals("/universities", server.takeRequest().path)
    }

    @Test
    fun `selecting a university loads its faculties`() = runBlocking {
        val vm = viewModel()

        vm.onUniversityChanged("uni")

        val state = awaitState(vm.state) { it.faculties.isNotEmpty() }
        assertEquals("fac", state.faculties.single().id)
    }

    @Test
    fun `valid form registers, lowercases the email and saves the session`() = runBlocking {
        val vm = viewModel(mapOf("POST /auth/register" to jsonResponse(AUTH_BODY, code = 201)))
        awaitState(vm.state) { it.universities.isNotEmpty() }

        vm.fillValidForm()
        vm.submit()

        awaitState(store.session) { it != null }
        assertEquals("access-1", store.current()?.accessToken)

        // İstekler: /universities, /universities/uni (fakülte), /auth/register
        server.takeRequest()
        server.takeRequest()
        val register = server.takeRequest()
        val body = register.body.readUtf8()
        assertEquals("/auth/register", register.path)
        assertTrue("Gövde: $body", body.contains("\"email\":\"ali@example.com\""))
        assertTrue("Gövde: $body", body.contains("\"departmentId\":\"dep\""))
    }

    @Test
    fun `duplicate registration shows the already registered message`() = runBlocking {
        val vm = viewModel(mapOf("POST /auth/register" to jsonResponse("{}", code = 409)))
        awaitState(vm.state) { it.universities.isNotEmpty() }

        vm.fillValidForm()
        vm.submit()

        val state = awaitState(vm.state) { it.errorMessage != null }
        assertEquals("Bu e-posta veya öğrenci numarası zaten kayıtlı", state.errorMessage)
        assertFalse(state.isLoading)
        assertNull(store.current())
    }

    @Test
    fun `changing the university clears the chosen department`() = runBlocking {
        val vm = viewModel()
        awaitState(vm.state) { it.universities.isNotEmpty() }
        vm.onUniversityChanged("uni")
        awaitState(vm.state) { it.faculties.isNotEmpty() }
        vm.onDepartmentChanged("dep")

        vm.onUniversityChanged("")

        assertEquals("", vm.state.value.departmentId)
        assertTrue(vm.state.value.faculties.isEmpty())
    }
}
