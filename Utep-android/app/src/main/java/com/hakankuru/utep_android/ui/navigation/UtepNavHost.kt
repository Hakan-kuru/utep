package com.hakankuru.utep_android.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.hakankuru.utep_android.core.session.SessionManager
import com.hakankuru.utep_android.core.session.SessionStore

// Kök navigasyon: oturum durumuna göre başlangıç ekranını seçer ve akış gruplarını bağlar.
// Rotalar: Destinations.kt. Gruplar: AuthGraph, MainGraph, ClubGraph, AdminGraph.kt.
@Composable
fun UtepNavHost(sessionStore: SessionStore, sessionManager: SessionManager) {
    val navController = rememberNavController()
    val session by sessionStore.session.collectAsState()
    val restored by sessionStore.restored.collectAsState()

    // Açılışta Firebase oturumu ve profil yüklenir; bitene kadar navigasyon beklenir.
    LaunchedEffect(Unit) { sessionManager.restore() }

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
        authGraph(navController)
        mainGraph(navController)
        clubGraph(navController)
        adminGraph(navController)
    }
}
