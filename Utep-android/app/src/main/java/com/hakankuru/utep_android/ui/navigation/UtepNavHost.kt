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
import com.hakankuru.utep_android.features.auth.ui.StartScreen
import com.hakankuru.utep_android.features.clubs.data.ClubRoleDto
import com.hakankuru.utep_android.features.clubs.ui.ClubApplicationScreen
import com.hakankuru.utep_android.features.clubs.ui.ClubMembersScreen
import com.hakankuru.utep_android.features.clubs.ui.ManagedClubsScreen
import com.hakankuru.utep_android.features.events.ui.EventDetailScreen
import com.hakankuru.utep_android.features.events.ui.EventsListScreen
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

    fun eventDetail(eventId: String) = "events/$eventId"
    const val MANAGED_CLUBS = "clubs/managed"
    const val MEMBERS = "club/{clubId}/members/{role}"

    fun members(clubId: String, role: ClubRoleDto) = "club/$clubId/members/${role.name}"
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
