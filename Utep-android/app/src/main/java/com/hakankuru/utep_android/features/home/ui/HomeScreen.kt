package com.hakankuru.utep_android.features.home.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.hakankuru.utep_android.features.applications.ui.MyApplicationsScreen
import com.hakankuru.utep_android.features.auth.data.SystemRoleDto
import com.hakankuru.utep_android.features.events.ui.EventsListScreen

// Giriş yapmış kullanıcının ana alanı: alt sekmeler. Kulüp ve yönetim panelleri profilden açılan bağımsız ekranlardır.
enum class MainTab(val label: String) {
    EVENTS("Etkinlikler"),
    APPLICATIONS("Başvurularım"),
    PROFILE("Profil"),
}

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onEventClick: (eventId: String) -> Unit,
    onApplyClubClick: () -> Unit,
    onClubPanelClick: () -> Unit,
    onAdminPanelClick: () -> Unit,
    onVerifyEmailClick: () -> Unit,
) {
    val state by viewModel.state.collectAsState()
    var tab by rememberSaveable { mutableStateOf(MainTab.EVENTS) }

    Scaffold(
        bottomBar = {
            NavigationBar {
                MainTab.entries.forEach { item ->
                    NavigationBarItem(
                        selected = tab == item,
                        onClick = { tab = item },
                        icon = {},
                        label = { Text(item.label) },
                    )
                }
            }
        },
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            when (tab) {
                MainTab.EVENTS -> EventsListScreen(
                    viewModel = hiltViewModel(),
                    onEventClick = onEventClick,
                )
                MainTab.APPLICATIONS -> MyApplicationsScreen(
                    viewModel = hiltViewModel(),
                    onEventClick = onEventClick,
                )
                MainTab.PROFILE -> ProfileTab(
                    state = state,
                    onApplyClubClick = onApplyClubClick,
                    onClubPanelClick = onClubPanelClick,
                    onAdminPanelClick = onAdminPanelClick,
                    onVerifyEmailClick = onVerifyEmailClick,
                    onSignOut = viewModel::signOut,
                    onRefresh = viewModel::refresh,
                )
            }
        }
    }
}

@Composable
private fun ProfileTab(
    state: HomeUiState,
    onApplyClubClick: () -> Unit,
    onClubPanelClick: () -> Unit,
    onAdminPanelClick: () -> Unit,
    onVerifyEmailClick: () -> Unit,
    onSignOut: () -> Unit,
    onRefresh: () -> Unit,
) {
    val user = state.user
    val access = profileAccess(
        isAdmin = user?.systemRole == SystemRoleDto.ADMIN,
        hasManagedClubs = state.hasManagedClubs,
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Profil", style = MaterialTheme.typography.headlineMedium)
        if (user != null) {
            Text("${user.firstName} ${user.lastName}", style = MaterialTheme.typography.titleLarge)
            Text(user.email, style = MaterialTheme.typography.bodyMedium)
            Text("Öğrenci no: ${user.studentNumber}", style = MaterialTheme.typography.bodyMedium)
            if (user.emailVerifiedAt != null) {
                Text("E-posta doğrulandı", style = MaterialTheme.typography.bodyMedium)
            } else {
                Text("E-posta doğrulanmadı", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
                OutlinedButton(onClick = onVerifyEmailClick, modifier = Modifier.fillMaxWidth()) {
                    Text("E-postayı doğrula")
                }
            }
        }
        state.errorMessage?.let { message ->
            Text(message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        }

        Button(onClick = onApplyClubClick, modifier = Modifier.fillMaxWidth()) {
            Text("Kulüp başvurusu yap")
        }
        if (access.showClubPanel) {
            OutlinedButton(onClick = onClubPanelClick, modifier = Modifier.fillMaxWidth()) {
                Text("Kulüp paneli")
            }
        }
        if (access.showAdminPanel) {
            OutlinedButton(onClick = onAdminPanelClick, modifier = Modifier.fillMaxWidth()) {
                Text("Yönetim paneli")
            }
        }
        OutlinedButton(onClick = onRefresh, modifier = Modifier.fillMaxWidth()) {
            Text("Bilgileri yenile")
        }
        OutlinedButton(onClick = onSignOut, modifier = Modifier.fillMaxWidth()) {
            Text("Çıkış yap")
        }
    }
}

// Profilde hangi panel girişlerinin görüneceği. Sunucu her uçta ayrıca yetki kontrolü yapar.
internal data class ProfileAccess(val showClubPanel: Boolean, val showAdminPanel: Boolean)

internal fun profileAccess(isAdmin: Boolean, hasManagedClubs: Boolean): ProfileAccess =
    ProfileAccess(showClubPanel = hasManagedClubs, showAdminPanel = isAdmin)
