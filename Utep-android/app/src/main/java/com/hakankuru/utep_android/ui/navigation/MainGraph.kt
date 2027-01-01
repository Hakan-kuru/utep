package com.hakankuru.utep_android.ui.navigation

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.hakankuru.utep_android.features.attendance.ui.MyAttendanceScreen
import com.hakankuru.utep_android.features.attendance.ui.MyAttendanceViewModel
import com.hakankuru.utep_android.features.auth.ui.EmailVerificationScreen
import com.hakankuru.utep_android.features.clubs.ui.ClubApplicationScreen
import com.hakankuru.utep_android.features.events.ui.EventDetailScreen
import com.hakankuru.utep_android.features.home.ui.HomeScreen
import com.hakankuru.utep_android.features.home.ui.HomeViewModel

// Giriş sonrası ana alan: alt sekmeler (etkinlikler, başvurularım, profil) ve bu sekmelerden açılan ekranlar.
internal fun NavGraphBuilder.mainGraph(navController: NavHostController) {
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
            onAttendanceClick = { navController.navigate(Routes.MY_ATTENDANCE) },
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

    composable(Routes.EMAIL_VERIFY) {
        EmailVerificationScreen(
            onBack = { navController.popBackStack() },
            onVerified = {
                navController.previousBackStackEntry?.savedStateHandle?.set(Routes.EMAIL_VERIFIED, true)
            },
        )
    }

    composable(Routes.MY_ATTENDANCE) {
        MyAttendanceScreen(
            viewModel = hiltViewModel<MyAttendanceViewModel>(),
            onBack = { navController.popBackStack() },
        )
    }
}
