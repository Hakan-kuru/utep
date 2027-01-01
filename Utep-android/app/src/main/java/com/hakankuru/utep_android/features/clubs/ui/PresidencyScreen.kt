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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.hakankuru.utep_android.features.clubs.data.ClubMemberDto
import com.hakankuru.utep_android.features.clubs.data.PresidencyTransferDto

@Composable
fun PresidencyScreen(
    viewModel: PresidencyViewModel,
    onBack: () -> Unit,
) {
    val state by viewModel.state.collectAsState()
    var confirmOpen by remember { mutableStateOf(false) }

    if (confirmOpen) {
        val candidate = state.candidates.firstOrNull { it.user.id == state.selectedCandidateId }
        AlertDialog(
            onDismissRequest = { confirmOpen = false },
            title = { Text("Devir talebi gönderilsin mi?") },
            text = {
                Text(
                    "${candidate?.user?.firstName.orEmpty()} ${candidate?.user?.lastName.orEmpty()} için başkanlık devir talebi açılır. " +
                        "Talep, yönetici onayından sonra geçerli olur.",
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    confirmOpen = false
                    viewModel.requestTransfer()
                }) { Text("Gönder") }
            },
            dismissButton = { TextButton(onClick = { confirmOpen = false }) { Text("Vazgeç") } },
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Başkanlık devri", style = MaterialTheme.typography.headlineMedium)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = viewModel::refresh, enabled = !state.isLoading && !state.busy) { Text("Yenile") }
            OutlinedButton(onClick = onBack) { Text("Geri dön") }
        }

        state.actionMessage?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
        state.loadError?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        if (state.isLoading) CircularProgressIndicator()

        if (!state.isLoading && state.loadError == null && canRequestTransfer(state.myRole)) {
            Text("Yeni talep", style = MaterialTheme.typography.titleMedium)
            if (state.candidates.isEmpty()) {
                Text("Devredilebilecek başka bir üye yok.", style = MaterialTheme.typography.bodyMedium)
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    items(state.candidates, key = { it.user.id }) { member ->
                        CandidateRow(
                            member = member,
                            selected = member.user.id == state.selectedCandidateId,
                            enabled = !state.busy,
                            onSelect = { viewModel.selectCandidate(member.user.id) },
                        )
                    }
                }
                Button(
                    onClick = { confirmOpen = true },
                    enabled = state.selectedCandidateId != null && !state.busy,
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("Devir talebi gönder") }
            }
        }

        if (!state.isLoading && state.loadError == null) {
            Text("Talepler", style = MaterialTheme.typography.titleMedium)
            if (state.transfers.isEmpty()) {
                Text("Henüz devir talebi yok.", style = MaterialTheme.typography.bodyMedium)
            }
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.transfers, key = { it.id }) { transfer ->
                    TransferCard(
                        transfer = transfer,
                        candidateName = state.memberNames[transfer.candidateId] ?: "Bilinmeyen üye",
                        canCancel = canCancelTransfer(transfer, myUserId = state.myUserId, myRole = state.myRole),
                        busy = state.busy,
                        onCancel = { viewModel.cancel(transfer.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun CandidateRow(member: ClubMemberDto, selected: Boolean, enabled: Boolean, onSelect: () -> Unit) {
    val label = "${member.user.firstName} ${member.user.lastName}"
    if (selected) {
        Button(onClick = onSelect, enabled = enabled, modifier = Modifier.fillMaxWidth()) { Text(label) }
    } else {
        OutlinedButton(onClick = onSelect, enabled = enabled, modifier = Modifier.fillMaxWidth()) { Text(label) }
    }
}

@Composable
private fun TransferCard(
    transfer: PresidencyTransferDto,
    candidateName: String,
    canCancel: Boolean,
    busy: Boolean,
    onCancel: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(transfer.status.label(), style = MaterialTheme.typography.titleMedium)
            Text("Aday: $candidateName", style = MaterialTheme.typography.bodySmall)
            if (canCancel) {
                OutlinedButton(onClick = onCancel, enabled = !busy) { Text("Talebi iptal et") }
            }
        }
    }
}
