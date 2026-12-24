package com.hakankuru.utep_android.features.clubs.ui

import androidx.lifecycle.SavedStateHandle
import com.hakankuru.utep_android.RoutingDispatcher
import com.hakankuru.utep_android.awaitState
import com.hakankuru.utep_android.features.clubs.data.ClubMembersApi
import com.hakankuru.utep_android.features.clubs.data.ClubMembersRepository
import com.hakankuru.utep_android.features.clubs.data.ClubRoleDto
import com.hakankuru.utep_android.features.clubs.data.MemberCandidateDto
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

private const val ROSTER = """
[
  {"id":"m1","role":"PRESIDENT","joinedAt":"2026-01-01T00:00:00.000Z",
   "user":{"id":"u1","firstName":"Ali","lastName":"Veli"}},
  {"id":"m2","role":"MANAGER","joinedAt":"2026-01-02T00:00:00.000Z",
   "user":{"id":"u2","firstName":"Ayşe","lastName":"Kara"}}
]
"""

private const val CANDIDATES = """
[{"id":"u3","firstName":"Mehmet","lastName":"Demir","studentNumber":"S3","clubRole":null}]
"""

class MembershipRulesTest {

    private fun candidate(role: ClubRoleDto?) =
        MemberCandidateDto(id = "x", firstName = "A", lastName = "B", clubRole = role)

    @Test
    fun `president can remove anyone except the president`() {
        assertTrue(canRemove(ClubRoleDto.PRESIDENT, ClubRoleDto.VICE_PRESIDENT))
        assertTrue(canRemove(ClubRoleDto.PRESIDENT, ClubRoleDto.MANAGER))
        assertFalse(canRemove(ClubRoleDto.PRESIDENT, ClubRoleDto.PRESIDENT))
    }

    @Test
    fun `vice president removes only managers and managers remove nobody`() {
        assertTrue(canRemove(ClubRoleDto.VICE_PRESIDENT, ClubRoleDto.MANAGER))
        assertFalse(canRemove(ClubRoleDto.VICE_PRESIDENT, ClubRoleDto.VICE_PRESIDENT))
        assertFalse(canRemove(ClubRoleDto.MANAGER, ClubRoleDto.MANAGER))
    }

    @Test
    fun `only the president assigns vice presidents, and nobody reassigns a president`() {
        assertEquals(
            listOf(ClubRoleDto.VICE_PRESIDENT, ClubRoleDto.MANAGER),
            assignableRoles(ClubRoleDto.PRESIDENT, candidate(null)),
        )
        assertEquals(
            listOf(ClubRoleDto.MANAGER),
            assignableRoles(ClubRoleDto.VICE_PRESIDENT, candidate(null)),
        )
        assertEquals(emptyList<ClubRoleDto>(), assignableRoles(ClubRoleDto.PRESIDENT, candidate(ClubRoleDto.PRESIDENT)))
        assertEquals(emptyList<ClubRoleDto>(), assignableRoles(ClubRoleDto.MANAGER, candidate(null)))
    }
}

class ClubMembersViewModelTest {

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

    private fun viewModel(
        role: String,
        vararg routes: Pair<String, MockResponse>,
    ): ClubMembersViewModel {
        server.dispatcher = RoutingDispatcher(mapOf(*routes))
        val repository = ClubMembersRepository(server.retrofit().create(ClubMembersApi::class.java))
        return ClubMembersViewModel(
            savedStateHandle = SavedStateHandle(mapOf("clubId" to "c1", "role" to role)),
            repository = repository,
        )
    }

    @Test
    fun `loads the roster and exposes the viewer role`() = runBlocking {
        val vm = viewModel("PRESIDENT", "GET /clubs/c1/members" to jsonResponse(ROSTER))

        val state = awaitState(vm.state) { it.members.size == 2 }

        assertEquals("Ali", state.members[0].user.firstName)
        assertEquals(ClubRoleDto.PRESIDENT, vm.myRole)
    }

    @Test
    fun `assigning a manager posts the role and reloads the roster`() = runBlocking {
        val vm = viewModel(
            "PRESIDENT",
            "GET /clubs/c1/members" to jsonResponse(ROSTER),
            "POST /clubs/c1/members" to jsonResponse("{}", code = 201),
        )
        awaitState(vm.state) { it.members.isNotEmpty() }

        vm.assign(
            MemberCandidateDto(id = "u3", firstName = "Mehmet", lastName = "Demir"),
            ClubRoleDto.MANAGER,
        )

        // Açılıştaki GET yükleme isteği kuyruğa girmiş olabilir; POST'u bekliyoruz.
        var request = server.takeRequest(5, TimeUnit.SECONDS)
        while (request != null && request.method != "POST") {
            request = server.takeRequest(5, TimeUnit.SECONDS)
        }
        val post = checkNotNull(request) { "POST isteği gönderilmedi" }
        assertTrue(post.body.readUtf8().contains("\"role\":\"MANAGER\""))
        val done = awaitState(vm.state) { it.infoMessage?.contains("atandı") == true }
        assertTrue(done.infoMessage!!.contains("atandı"))
    }

    @Test
    fun `a forbidden removal shows a permission message`() = runBlocking {
        val vm = viewModel(
            "VICE_PRESIDENT",
            "GET /clubs/c1/members" to jsonResponse(ROSTER),
            "DELETE /clubs/c1/members/u2" to jsonResponse("{}", code = 403),
        )
        awaitState(vm.state) { it.members.isNotEmpty() }

        vm.remove(vm.state.value.members[1])

        val state = awaitState(vm.state) { it.errorMessage != null }
        assertEquals("Bu işlem için kulüpte yetkiniz yok", state.errorMessage)
    }

    @Test
    fun `a search shorter than two characters is refused without a request`() = runBlocking {
        val vm = viewModel("PRESIDENT", "GET /clubs/c1/members" to jsonResponse(ROSTER))
        awaitState(vm.state) { it.members.isNotEmpty() }
        val requestsBefore = server.requestCount

        vm.onQueryChanged("m")
        vm.search()

        assertEquals(requestsBefore, server.requestCount)
        assertEquals("En az 2 karakter girin", vm.state.value.errorMessage)
        assertNull(vm.state.value.infoMessage)
    }

    @Test
    fun `searching sends the query to the candidates endpoint`() = runBlocking {
        val vm = viewModel(
            "PRESIDENT",
            "GET /clubs/c1/members" to jsonResponse(ROSTER),
            "GET /clubs/c1/member-candidates?q=Mehmet" to jsonResponse(CANDIDATES),
        )
        awaitState(vm.state) { it.members.isNotEmpty() }

        vm.onQueryChanged("Mehmet")
        vm.search()

        val state = awaitState(vm.state) { it.candidates.isNotEmpty() }
        assertEquals("Mehmet", state.candidates[0].firstName)
    }
}
