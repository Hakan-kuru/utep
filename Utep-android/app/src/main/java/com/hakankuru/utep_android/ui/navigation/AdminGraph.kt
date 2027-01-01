package com.hakankuru.utep_android.ui.navigation

import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.hakankuru.utep_android.features.admin.ui.AdminClubApprovalsScreen
import com.hakankuru.utep_android.features.admin.ui.AdminCreateClubScreen
import com.hakankuru.utep_android.features.admin.ui.AdminPanelScreen
import com.hakankuru.utep_android.features.admin.ui.AdminPresidencyScreen
import com.hakankuru.utep_android.features.admin.ui.AdminPresidencyViewModel

// Yönetim paneli (yalnızca ADMIN). Sunucu her uçta ayrıca yetki kontrolü yapar.
internal fun NavGraphBuilder.adminGraph(navController: NavHostController) {
    composable(Routes.ADMIN_PANEL) {
        AdminPanelScreen(
            onBack = { navController.popBackStack() },
            onClubApprovalsClick = { navController.navigate(Routes.ADMIN_CLUBS) },
            onCreateClubClick = { navController.navigate(Routes.ADMIN_CREATE_CLUB) },
            onPresidencyClick = { navController.navigate(Routes.ADMIN_PRESIDENCY) },
        )
    }

    composable(Routes.ADMIN_CLUBS) {
        AdminClubApprovalsScreen(
            viewModel = hiltViewModel(),
            onBack = { navController.popBackStack() },
        )
    }

    composable(Routes.ADMIN_PRESIDENCY) {
        AdminPresidencyScreen(
            viewModel = hiltViewModel<AdminPresidencyViewModel>(),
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
