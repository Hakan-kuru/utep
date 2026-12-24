package com.hakankuru.utep_android.features.admin.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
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
import com.hakankuru.utep_android.features.admin.data.AdminClubApplicationDto

@Composable
fun AdminClubApprovalsScreen(
    viewModel: AdminClubApprovalsViewModel,
    onBack: () -> Unit,
) {
    val state by viewModel.state.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Kulüp başvuruları", style = MaterialTheme.typography.headlineMedium)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = viewModel::refresh, enabled = !state.isLoading) {
                Text("Yenile")
            }
            OutlinedButton(onClick = onBack) {
                Text("Geri dön")
            }
        }

        state.infoMessage?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
        state.errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        when {
            state.isLoading && state.clubs.isEmpty() -> CircularProgressIndicator()
            !state.isLoading && state.clubs.isEmpty() && state.errorMessage == null ->
                Text("Bekleyen kulüp başvurusu yok.", style = MaterialTheme.typography.bodyLarge)
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(state.clubs, key = { it.id }) { club ->
                PendingClubCard(
                    club = club,
                    busy = state.busyClubId == club.id,
                    actionsEnabled = state.busyClubId == null,
                    onApprove = { viewModel.approve(club.id) },
                    onReject = { viewModel.reject(club.id) },
                )
            }
        }
    }
}

@Composable
private fun PendingClubCard(
    club: AdminClubApplicationDto,
    busy: Boolean,
    actionsEnabled: Boolean,
    onApprove: () -> Unit,
    onReject: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(club.name, style = MaterialTheme.typography.titleMedium)
            Text(
                "Temsilci: ${club.representative.firstName} ${club.representative.lastName}",
                style = MaterialTheme.typography.bodyMedium,
            )
            club.description?.let {
                Text(it, style = MaterialTheme.typography.bodySmall)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onApprove, enabled = actionsEnabled) {
                    if (busy) {
                        CircularProgressIndicator(modifier = Modifier.padding(2.dp), strokeWidth = 2.dp)
                    } else {
                        Text("Onayla")
                    }
                }
                OutlinedButton(onClick = onReject, enabled = actionsEnabled) {
                    Text("Reddet")
                }
            }
        }
    }
}
