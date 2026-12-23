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
import com.hakankuru.utep_android.features.auth.ui.StartScreen
import com.hakankuru.utep_android.features.home.ui.HomeScreen

private object Routes {
    const val START = "start"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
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
            HomeScreen(viewModel = hiltViewModel())
        }
    }
}
