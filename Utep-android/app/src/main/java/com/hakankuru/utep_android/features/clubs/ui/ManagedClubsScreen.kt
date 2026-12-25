package com.hakankuru.utep_android.features.clubs.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.hakankuru.utep_android.features.clubs.data.ClubRoleDto
import com.hakankuru.utep_android.features.clubs.data.ManagedClubDto

@Composable
fun ManagedClubsScreen(
    viewModel: ManagedClubsViewModel,
    onBack: () -> Unit,
    onClubClick: (clubId: String, role: ClubRoleDto) -> Unit,
    onEventsClick: (clubId: String) -> Unit,
) {
    val state by viewModel.state.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Yönettiğim kulüpler", style = MaterialTheme.typography.headlineMedium)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = viewModel::refresh, enabled = !state.isLoading) {
                Text("Yenile")
            }
            OutlinedButton(onClick = onBack) {
                Text("Geri dön")
            }
        }

        state.errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        when {
            state.isLoading && state.clubs.isEmpty() -> CircularProgressIndicator()
            !state.isLoading && state.clubs.isEmpty() && state.errorMessage == null ->
                Text("Yönettiğiniz bir kulüp yok.", style = MaterialTheme.typography.bodyLarge)
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(state.clubs, key = { it.id }) { club ->
                ManagedClubCard(
                    club = club,
                    onMembersClick = { onClubClick(club.id, club.role) },
                    onEventsClick = { onEventsClick(club.id) },
                )
            }
        }
    }
}

@Composable
private fun ManagedClubCard(club: ManagedClubDto, onMembersClick: () -> Unit, onEventsClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(club.name, style = MaterialTheme.typography.titleMedium)
            Text(club.role.label(), style = MaterialTheme.typography.bodyMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onMembersClick) {
                    Text("Üyeleri yönet")
                }
                OutlinedButton(onClick = onEventsClick) {
                    Text("Etkinlikler")
                }
            }
        }
    }
}

private fun ClubRoleDto.label(): String = when (this) {
    ClubRoleDto.PRESIDENT -> "Başkan"
    ClubRoleDto.VICE_PRESIDENT -> "Başkan yardımcısı"
    ClubRoleDto.MANAGER -> "Yönetici"
}
