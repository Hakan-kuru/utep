package com.hakankuru.utep_android.features.home.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape


import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.hakankuru.utep_android.features.applications.ui.MyApplicationsScreen
import com.hakankuru.utep_android.features.auth.data.SystemRoleDto
import com.hakankuru.utep_android.features.events.ui.EventsListScreen
import com.hakankuru.utep_android.ui.components.AppCard
import com.hakankuru.utep_android.ui.components.BannerTone
import com.hakankuru.utep_android.ui.components.MessageBanner
import com.hakankuru.utep_android.ui.components.SectionTitle
import com.hakankuru.utep_android.ui.components.StatusChip
import com.hakankuru.utep_android.ui.components.ChipTone
import com.hakankuru.utep_android.ui.components.UtepScreen
import com.hakankuru.utep_android.ui.components.ActionRow

import com.hakankuru.utep_android.ui.theme.Spacing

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
    onAttendanceClick: () -> Unit,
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
                        label = { Text(item.label, style = MaterialTheme.typography.labelMedium) },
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
                    onAttendanceClick = onAttendanceClick,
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
    onAttendanceClick: () -> Unit,
    onSignOut: () -> Unit,
    onRefresh: () -> Unit,
) {
    val user = state.user
    val access = profileAccess(
        isAdmin = user?.systemRole == SystemRoleDto.ADMIN,
        hasManagedClubs = state.hasManagedClubs,
    )

    UtepScreen(title = "Profil", subtitle = "Hesabınız ve kısayollarınız") {
        if (user != null) {
            AppCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .background(MaterialTheme.colorScheme.primary, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "${user.firstName.firstOrNull() ?: ' '}${user.lastName.firstOrNull() ?: ' '}".trim(),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                    }
                    Column(
                        modifier = Modifier.padding(start = Spacing.lg),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text("${user.firstName} ${user.lastName}", style = MaterialTheme.typography.titleLarge)
                        Text(user.email, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    StatusChip("Öğrenci no ${user.studentNumber}", ChipTone.NEUTRAL)
                    if (user.emailVerifiedAt != null) {
                        StatusChip("E-posta doğrulandı", ChipTone.SUCCESS)
                    } else {
                        StatusChip("E-posta doğrulanmadı", ChipTone.WARNING)
                    }
                }
                if (user.emailVerifiedAt == null) {
                    ActionRow(
                        title = "E-postanızı doğrulayın",
                        subtitle = "Doğrulama bağlantısını e-postanıza gönderebiliriz.",
                        onClick = onVerifyEmailClick,
                    )
                }
            }
        }

        state.errorMessage?.let { MessageBanner(it, BannerTone.ERROR) }

        SectionTitle("Etkinliklerim")
        AppCard {
            ActionRow(title = "Yoklamalarım", subtitle = "Katıldığınız etkinlikler ve QR ile yoklama", onClick = onAttendanceClick)
        }

        SectionTitle("Kulüp")
        AppCard {
            ActionRow(title = "Kulüp başvurusu yap", subtitle = "Yeni bir kulüp kurmak için başvurun", onClick = onApplyClubClick)
            if (access.showClubPanel) {
                ActionRow(title = "Kulüp paneli", subtitle = "Yönettiğiniz kulüpler ve etkinlikler", onClick = onClubPanelClick)
            }
        }

        if (access.showAdminPanel) {
            SectionTitle("Yönetim")
            AppCard {
                ActionRow(title = "Yönetim paneli", subtitle = "Kulüp onayları ve başkanlık devirleri", onClick = onAdminPanelClick)
            }
        }

        SectionTitle("Hesap")
        AppCard {
            ActionRow(title = "Bilgileri yenile", subtitle = "Profil ve yetkilerinizi sunucudan alın", onClick = onRefresh)
            ActionRow(title = "Çıkış yap", subtitle = null, onClick = onSignOut, destructive = true)
        }
    }
}

// Profilde hangi panel girişlerinin görüneceği. Sunucu her uçta ayrıca yetki kontrolü yapar.
internal data class ProfileAccess(val showClubPanel: Boolean, val showAdminPanel: Boolean)

internal fun profileAccess(isAdmin: Boolean, hasManagedClubs: Boolean): ProfileAccess =
    ProfileAccess(showClubPanel = hasManagedClubs, showAdminPanel = isAdmin)
