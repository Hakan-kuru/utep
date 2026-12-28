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
import com.hakankuru.utep_android.features.admin.ui.AdminClubApprovalsScreen
import com.hakankuru.utep_android.features.admin.ui.AdminCreateClubScreen
import com.hakankuru.utep_android.features.admin.ui.AdminPanelScreen
import com.hakankuru.utep_android.features.applications.ui.ManageEventApplicationsScreen
import com.hakankuru.utep_android.features.applications.ui.ManageEventApplicationsViewModel
import com.hakankuru.utep_android.features.auth.ui.EmailVerificationScreen
import com.hakankuru.utep_android.features.auth.ui.ForgotPasswordScreen
import com.hakankuru.utep_android.features.auth.ui.LoginScreen
import com.hakankuru.utep_android.features.auth.ui.PasswordResetScreen
import com.hakankuru.utep_android.features.auth.ui.RegisterScreen
import com.hakankuru.utep_android.features.auth.ui.StartScreen
import com.hakankuru.utep_android.features.clubs.data.ClubRoleDto
import com.hakankuru.utep_android.features.clubs.ui.ClubApplicationScreen
import com.hakankuru.utep_android.features.clubs.ui.ClubMembersScreen
import com.hakankuru.utep_android.features.clubs.ui.ManagedClubsScreen
import com.hakankuru.utep_android.features.events.ui.ClubEventsScreen
import com.hakankuru.utep_android.features.events.ui.ClubEventsViewModel
import com.hakankuru.utep_android.features.events.ui.EventDetailScreen
import com.hakankuru.utep_android.features.events.ui.NewEventScreen
import com.hakankuru.utep_android.features.home.ui.HomeScreen
import com.hakankuru.utep_android.features.home.ui.HomeViewModel
import android.net.Uri

private object Routes {
    const val START = "start"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val FORGOT_PASSWORD = "password/forgot"
    const val RESET_PASSWORD = "password/reset/{email}"
    fun resetPassword(email: String) = "password/reset/${Uri.encode(email)}"

    // Profilden açılan e-posta doğrulama ekranı.
    const val EMAIL_VERIFY = "account/email"

    // Doğrulama tamamlanınca Home'a haber verilir; Home profili yeniler.
    const val EMAIL_VERIFIED = "email_verified"

    // Giriş yapmış kullanıcının ana alanı (alt sekmeler). Etkinlik ve başvurularım sekmelerin içindedir.
    const val HOME = "home"
    const val EVENT_DETAIL = "events/{eventId}"
    fun eventDetail(eventId: String) = "events/$eventId"

    const val CLUB_APPLY = "club/apply"

    // Kulüp paneli (yönetilen kulüpler) ve altındaki ekranlar.
    const val MANAGED_CLUBS = "clubs/managed"
    const val MEMBERS = "club/{clubId}/members/{role}"
    fun members(clubId: String, role: ClubRoleDto) = "club/$clubId/members/${role.name}"
    const val CLUB_EVENTS = "club/{clubId}/events"
    fun clubEvents(clubId: String) = "club/$clubId/events"
    const val NEW_EVENT = "club/{clubId}/events/new"
    fun newEvent(clubId: String) = "club/$clubId/events/new"
    const val MANAGE_EVENT = "events/{eventId}/manage"
    fun manageEvent(eventId: String) = "events/$eventId/manage"

    // Yönetim paneli (yalnızca ADMIN) ve altındaki ekranlar.
    const val ADMIN_PANEL = "admin/panel"
    const val ADMIN_CLUBS = "admin/clubs"
    const val ADMIN_CREATE_CLUB = "admin/clubs/new"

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
                onForgotPasswordClick = { navController.navigate(Routes.FORGOT_PASSWORD) },
            )
        }

        composable(Routes.FORGOT_PASSWORD) {
            ForgotPasswordScreen(
                onBack = { navController.popBackStack() },
                onCodeSent = { email -> navController.navigate(Routes.resetPassword(email)) },
            )
        }

        composable(Routes.RESET_PASSWORD) {
            PasswordResetScreen(
                onDone = {
                    // Şifre değişti: giriş ekranına dön. Eski oturumlar sunucuda kapatıldı.
                    navController.popBackStack(Routes.LOGIN, inclusive = false)
                },
            )
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                viewModel = hiltViewModel(),
                onLoginClick = { navController.navigate(Routes.LOGIN) },
            )
        }

        composable(Routes.HOME) { entry ->
            val homeViewModel: HomeViewModel = hiltViewModel()
            val verified by entry.savedStateHandle
                .getStateFlow(Routes.EMAIL_VERIFIED, false)
                .collectAsState()
            // Doğrulama ekranından dönüldüğünde profildeki e-posta durumu yenilenir.
            LaunchedEffect(verified) {
                if (verified) {
                    homeViewModel.refresh()
                    entry.savedStateHandle[Routes.EMAIL_VERIFIED] = false
                }
            }
            HomeScreen(
                viewModel = homeViewModel,
                onEventClick = { id -> navController.navigate(Routes.eventDetail(id)) },
                onApplyClubClick = { navController.navigate(Routes.CLUB_APPLY) },
                onClubPanelClick = { navController.navigate(Routes.MANAGED_CLUBS) },
                onAdminPanelClick = { navController.navigate(Routes.ADMIN_PANEL) },
                onVerifyEmailClick = { navController.navigate(Routes.EMAIL_VERIFY) },
            )
        }

        composable(Routes.EMAIL_VERIFY) {
            EmailVerificationScreen(
                onBack = { navController.popBackStack() },
                onVerified = {
                    navController.previousBackStackEntry?.savedStateHandle?.set(Routes.EMAIL_VERIFIED, true)
                },
            )
        }

        composable(Routes.EVENT_DETAIL) {
            EventDetailScreen(
                viewModel = hiltViewModel(),
                onBack = { navController.popBackStack() },
            )
        }

        composable(Routes.CLUB_APPLY) {
            ClubApplicationScreen(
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

        composable(Routes.MEMBERS) {
            ClubMembersScreen(
                viewModel = hiltViewModel(),
                onBack = { navController.popBackStack() },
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

        composable(Routes.MANAGE_EVENT) {
            ManageEventApplicationsScreen(
                viewModel = hiltViewModel<ManageEventApplicationsViewModel>(),
                onBack = { navController.popBackStack() },
            )
        }

        composable(Routes.ADMIN_PANEL) {
            AdminPanelScreen(
                onBack = { navController.popBackStack() },
                onClubApprovalsClick = { navController.navigate(Routes.ADMIN_CLUBS) },
                onCreateClubClick = { navController.navigate(Routes.ADMIN_CREATE_CLUB) },
            )
        }

        composable(Routes.ADMIN_CLUBS) {
            AdminClubApprovalsScreen(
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
    }
}
