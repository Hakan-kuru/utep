package com.hakankuru.utep_android.features.auth.ui

import com.hakankuru.utep_android.FakeFirebaseAuth
import com.hakankuru.utep_android.RoutingDispatcher
import com.hakankuru.utep_android.USER_JSON
import com.hakankuru.utep_android.awaitState
import com.hakankuru.utep_android.core.session.SessionManager
import com.hakankuru.utep_android.core.session.SessionStore
import com.hakankuru.utep_android.features.auth.data.AuthRepository
import com.hakankuru.utep_android.features.users.data.UserRepository
import com.hakankuru.utep_android.features.users.data.UsersApi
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
import org.junit.Before
import org.junit.Test

class LoginViewModelTest {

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

    private fun build(auth: FakeFirebaseAuth, routes: Map<String, MockResponse>): Triple<LoginViewModel, SessionStore, FakeFirebaseAuth> {
        server.dispatcher = RoutingDispatcher(routes)
        val api = server.retrofit().create(UsersApi::class.java)
        val users = UserRepository(api)
        val store = SessionStore()
        val manager = SessionManager(store, auth, users)
        return Triple(LoginViewModel(AuthRepository(auth, api), manager), store, auth)
    }

    @Test
    fun `successful sign-in loads the local profile into the session`() = runBlocking {
        val (vm, store, _) = build(
            FakeFirebaseAuth(),
            mapOf("GET /users/me" to jsonResponse(USER_JSON)),
        )

        vm.onEmailChanged("a@b.com")
        vm.onPasswordChanged("Secret123")
        vm.submit()

        awaitState(store.session) { it != null }
        assertEquals("a@b.com", store.current()?.email)
    }

    @Test
    fun `a Firebase account without a profile is signed out with a message`() = runBlocking {
        val (vm, store, auth) = build(
            FakeFirebaseAuth(),
            mapOf("GET /users/me" to MockResponse().setResponseCode(401)),
        )

        vm.onEmailChanged("a@b.com")
        vm.onPasswordChanged("Secret123")
        vm.submit()

        awaitState(vm.state) { it.errorMessage == LoginViewModel.PROFILE_MISSING }
        assertFalse(auth.isSignedIn)
        assertEquals(null, store.current())
    }
}
