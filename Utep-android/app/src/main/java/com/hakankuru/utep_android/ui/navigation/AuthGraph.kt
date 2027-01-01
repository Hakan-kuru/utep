package com.hakankuru.utep_android.ui.navigation

import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.hakankuru.utep_android.features.auth.ui.ForgotPasswordScreen
import com.hakankuru.utep_android.features.auth.ui.LoginScreen
import com.hakankuru.utep_android.features.auth.ui.RegisterScreen
import com.hakankuru.utep_android.features.auth.ui.StartScreen

// Giriş öncesi akış: karşılama, giriş, kayıt, şifre sıfırlama.
internal fun NavGraphBuilder.authGraph(navController: NavHostController) {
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

    composable(Routes.REGISTER) {
        RegisterScreen(
            viewModel = hiltViewModel(),
            onLoginClick = { navController.navigate(Routes.LOGIN) },
        )
    }

    composable(Routes.FORGOT_PASSWORD) {
        ForgotPasswordScreen(onBack = { navController.popBackStack() })
    }
}
