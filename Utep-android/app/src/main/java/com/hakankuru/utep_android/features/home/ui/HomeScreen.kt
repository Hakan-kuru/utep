package com.hakankuru.utep_android.features.home.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.hakankuru.utep_android.features.auth.data.SystemRoleDto

// Geçici ana ekran: giriş/kayıt akışının sonunda kullanıcıyı karşılar. Etkinlik ekranları sonraki adımda.
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onApplyClubClick: () -> Unit = {},
    onAdminClubsClick: () -> Unit = {},
    onManagedClubsClick: () -> Unit = {},
    onAdminCreateClubClick: () -> Unit = {},
    onEventsClick: () -> Unit = {},
    onMyApplicationsClick: () -> Unit = {},
) {
    val state by viewModel.state.collectAsState()
    val user = state.user
    // Yönetici bölümü yalnızca ADMIN sistem rolüne gösterilir; yetki yine backend'de kontrol edilir.
    val isAdmin = user?.systemRole == SystemRoleDto.ADMIN

    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        if (user != null) {
            Text("Hoş geldin, ${user.firstName}", style = MaterialTheme.typography.headlineMedium)
            Text(
                "${user.email} · ${user.studentNumber}",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
        state.errorMessage?.let { message ->
            Text(
                message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
        Button(
            onClick = onApplyClubClick,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 32.dp),
        ) {
            Text("Kulüp başvurusu yap")
        }
        OutlinedButton(
            onClick = onManagedClubsClick,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
        ) {
            Text("Yönettiğim kulüpler")
        }

        if (isAdmin) {
            Button(
                onClick = onAdminClubsClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
            ) {
                Text("Kulüp başvurularını yönet")
            }
            Button(
                onClick = onAdminCreateClubClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
            ) {
                Text("Kulüp aç (admin)")
            }
        }

        OutlinedButton(
            onClick = onEventsClick,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
        ) {
            Text("Etkinlikler")
        }

        OutlinedButton(
            onClick = onMyApplicationsClick,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
        ) {
            Text("Başvurularım")
        }

        OutlinedButton(
            onClick = viewModel::signOut,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
        ) {
            Text("Çıkış yap")
        }
    }
}
