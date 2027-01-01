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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.hakankuru.utep_android.features.admin.data.AdminPresidencyTransferDto

@Composable
fun AdminPresidencyScreen(
    viewModel: AdminPresidencyViewModel,
    onBack: () -> Unit,
) {
    val state by viewModel.state.collectAsState()
    var confirm by remember { mutableStateOf<Pair<AdminPresidencyTransferDto, Boolean>?>(null) }

    confirm?.let { (transfer, approve) ->
        AlertDialog(
            onDismissRequest = { confirm = null },
            title = { Text(if (approve) "Devir onaylansın mı?" else "Talep reddedilsin mi?") },
            text = {
                Text(
                    if (approve) {
                        "${transfer.club.name} kulübünün başkanlığı ${transfer.candidate.firstName} ${transfer.candidate.lastName} kişisine geçer. " +
                            "Mevcut başkan başkan yardımcısı yerine yönetici olur."
                    } else {
                        "Talep reddedilir ve kulüpte değişiklik olmaz."
                    },
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    confirm = null
                    if (approve) viewModel.approve(transfer.id) else viewModel.reject(transfer.id)
                }) { Text(if (approve) "Onayla" else "Reddet") }
            },
            dismissButton = { TextButton(onClick = { confirm = null }) { Text("Vazgeç") } },
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Başkanlık devirleri", style = MaterialTheme.typography.headlineMedium)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = viewModel::refresh, enabled = !state.isLoading && state.busyId == null) { Text("Yenile") }
            OutlinedButton(onClick = onBack) { Text("Geri dön") }
        }

        state.infoMessage?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
        state.errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        when {
            state.isLoading && state.transfers.isEmpty() -> CircularProgressIndicator()
            !state.isLoading && state.transfers.isEmpty() && state.errorMessage == null ->
                Text("Bekleyen devir talebi yok.", style = MaterialTheme.typography.bodyLarge)
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(state.transfers, key = { it.id }) { transfer ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(transfer.club.name, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Talep eden: ${transfer.requestedBy.firstName} ${transfer.requestedBy.lastName}",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Text(
                            "Yeni başkan adayı: ${transfer.candidate.firstName} ${transfer.candidate.lastName}",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        val busy = state.busyId != null
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { confirm = transfer to true }, enabled = !busy) { Text("Onayla") }
                            OutlinedButton(onClick = { confirm = transfer to false }, enabled = !busy) { Text("Reddet") }
                        }
                    }
                }
            }
        }
    }
}
