package com.hakankuru.utep_android.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.hakankuru.utep_android.core.session.SessionStore
import com.hakankuru.utep_android.features.auth.ui.LoginScreen
import com.hakankuru.utep_android.features.auth.ui.RegisterScreen
import com.hakankuru.utep_android.features.admin.ui.AdminClubApprovalsScreen
import com.hakankuru.utep_android.features.admin.ui.AdminCreateClubScreen
import com.hakankuru.utep_android.features.applications.ui.ManageEventApplicationsScreen
import com.hakankuru.utep_android.features.applications.ui.ManageEventApplicationsViewModel
import com.hakankuru.utep_android.features.applications.ui.MyApplicationsScreen
import com.hakankuru.utep_android.features.applications.ui.MyApplicationsViewModel
import com.hakankuru.utep_android.features.auth.ui.StartScreen
import com.hakankuru.utep_android.features.clubs.data.ClubRoleDto
import com.hakankuru.utep_android.features.clubs.ui.ClubApplicationScreen
import com.hakankuru.utep_android.features.clubs.ui.ClubMembersScreen
import com.hakankuru.utep_android.features.clubs.ui.ManagedClubsScreen
import com.hakankuru.utep_android.features.events.ui.ClubEventsScreen
import com.hakankuru.utep_android.features.events.ui.ClubEventsViewModel
import com.hakankuru.utep_android.features.events.ui.EventDetailScreen
import com.hakankuru.utep_android.features.events.ui.EventsListScreen
import com.hakankuru.utep_android.features.events.ui.NewEventScreen
import com.hakankuru.utep_android.features.home.ui.HomeScreen

private object Routes {
    const val START = "start"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
    const val CLUB_APPLY = "club/apply"
    const val ADMIN_CLUBS = "admin/clubs"
    const val ADMIN_CREATE_CLUB = "admin/clubs/new"
    const val EVENTS = "events"
    const val EVENT_DETAIL = "events/{eventId}"
    const val MY_APPLICATIONS = "applications/mine"
    const val MANAGE_EVENT = "events/{eventId}/manage"

    fun manageEvent(eventId: String) = "events/$eventId/manage"

    fun eventDetail(eventId: String) = "events/$eventId"
    const val MANAGED_CLUBS = "clubs/managed"
    const val MEMBERS = "club/{clubId}/members/{role}"

    fun members(clubId: String, role: ClubRoleDto) = "club/$clubId/members/${role.name}"

    const val CLUB_EVENTS = "club/{clubId}/events"
    const val NEW_EVENT = "club/{clubId}/events/new"

    fun clubEvents(clubId: String) = "club/$clubId/events"
    fun newEvent(clubId: String) = "club/$clubId/events/new"

    // Yeni etkinlik yayınlanınca geri dönülen listeye bu anahtarla haber verilir.
    const val EVENTS_CHANGED = "events_changed"
}

@Composable
fun UtepNavHost(sessionStore: SessionStore) {
    val navController = rememberNavController()
    val session by sessionStore.session.collectAsState()
    val restored by sessionStore.restored.collectAsState()

    // Oturum durumu tek kaynak: giriş/kayıt başarılıysa Home'a, oturum kapanınca Start'a geçilir.
    LaunchedEffect(session, restored) {
        if (!restored) return@LaunchedEffect
        val target = if (session != null) Routes.HOME else Routes.START
        if (navController.currentBackStackEntry?.destination?.route != target) {
            navController.navigate(target) {
                popUpTo(navController.graph.id) { inclusive = true }
            }
        }
    }

    // Kayıtlı oturum okunmadan hangi ekranın açılacağı belli değil; bu yüzden NavHost beklenir.
    if (!restored) return

    NavHost(
        navController = navController,
        startDestination = if (session != null) Routes.HOME else Routes.START,
    ) {
        composable(Routes.START) {
            StartScreen(
                onLoginClick = { navController.navigate(Routes.LOGIN) },
                onRegisterClick = { navController.navigate(Routes.REGISTER) },
            )
        }

        composable(Routes.LOGIN) {
            LoginScreen(
                viewModel = hiltViewModel(),
                onRegisterClick = { navController.navigate(Routes.REGISTER) },
            )
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                viewModel = hiltViewModel(),
                onLoginClick = { navController.navigate(Routes.LOGIN) },
            )
        }

        composable(Routes.HOME) {
            HomeScreen(
                viewModel = hiltViewModel(),
                onApplyClubClick = { navController.navigate(Routes.CLUB_APPLY) },
                onAdminClubsClick = { navController.navigate(Routes.ADMIN_CLUBS) },
                onManagedClubsClick = { navController.navigate(Routes.MANAGED_CLUBS) },
                onAdminCreateClubClick = { navController.navigate(Routes.ADMIN_CREATE_CLUB) },
                onEventsClick = { navController.navigate(Routes.EVENTS) },
                onMyApplicationsClick = { navController.navigate(Routes.MY_APPLICATIONS) },
            )
        }

        composable(Routes.CLUB_APPLY) {
            ClubApplicationScreen(
                viewModel = hiltViewModel(),
                onBack = { navController.popBackStack() },
            )
        }

        composable(Routes.ADMIN_CLUBS) {
            AdminClubApprovalsScreen(
                viewModel = hiltViewModel(),
                onBack = { navController.popBackStack() },
            )
        }

        composable(Routes.EVENTS) {
            EventsListScreen(
                viewModel = hiltViewModel(),
                onBack = { navController.popBackStack() },
                onEventClick = { id -> navController.navigate(Routes.eventDetail(id)) },
            )
        }

        composable(Routes.MY_APPLICATIONS) {
            MyApplicationsScreen(
                viewModel = hiltViewModel<MyApplicationsViewModel>(),
                onBack = { navController.popBackStack() },
                onEventClick = { id -> navController.navigate(Routes.eventDetail(id)) },
            )
        }

        composable(Routes.EVENT_DETAIL) {
            EventDetailScreen(
                viewModel = hiltViewModel(),
                onBack = { navController.popBackStack() },
            )
        }

        composable(Routes.ADMIN_CREATE_CLUB) {
            AdminCreateClubScreen(
                viewModel = hiltViewModel(),
                onBack = { navController.popBackStack() },
            )
        }

        composable(Routes.MANAGED_CLUBS) {
            ManagedClubsScreen(
                viewModel = hiltViewModel(),
                onBack = { navController.popBackStack() },
                onClubClick = { clubId, role -> navController.navigate(Routes.members(clubId, role)) },
                onEventsClick = { clubId -> navController.navigate(Routes.clubEvents(clubId)) },
            )
        }

        composable(Routes.CLUB_EVENTS) { entry ->
            val clubId = entry.arguments?.getString("clubId").orEmpty()
            val handle = entry.savedStateHandle
            val changed by handle.getStateFlow(Routes.EVENTS_CHANGED, false).collectAsState()
            val viewModel: ClubEventsViewModel = hiltViewModel(entry)
            // Yeni etkinlik yayınlanıp geri dönülünce liste yeniden yüklenir.
            LaunchedEffect(changed) {
                if (changed) {
                    viewModel.refresh()
                    handle[Routes.EVENTS_CHANGED] = false
                }
            }
            ClubEventsScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onNewEventClick = { navController.navigate(Routes.newEvent(clubId)) },
                onManageEventClick = { id -> navController.navigate(Routes.manageEvent(id)) },
            )
        }

        composable(Routes.MANAGE_EVENT) {
            ManageEventApplicationsScreen(
                viewModel = hiltViewModel<ManageEventApplicationsViewModel>(),
                onBack = { navController.popBackStack() },
            )
        }

        composable(Routes.NEW_EVENT) { entry ->
            NewEventScreen(
                viewModel = hiltViewModel(entry),
                onBack = { navController.popBackStack() },
                onPublished = {
                    navController.previousBackStackEntry?.savedStateHandle?.set(Routes.EVENTS_CHANGED, true)
                    navController.popBackStack()
                },
            )
        }

        composable(Routes.MEMBERS) {
            ClubMembersScreen(
                viewModel = hiltViewModel(),
                onBack = { navController.popBackStack() },
            )
        }
    }
}
