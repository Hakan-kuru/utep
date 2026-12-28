package com.hakankuru.utep_android.features.applications.ui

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
import com.hakankuru.utep_android.features.applications.data.MyApplicationDto
import com.hakankuru.utep_android.features.events.data.formatEventDate

@Composable
fun MyApplicationsScreen(
    viewModel: MyApplicationsViewModel,
    onBack: (() -> Unit)? = null,
    onEventClick: (eventId: String) -> Unit,
) {
    val state by viewModel.state.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Başvurularım", style = MaterialTheme.typography.headlineMedium)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = viewModel::refresh, enabled = !state.isLoading) { Text("Yenile") }
            onBack?.let { back -> OutlinedButton(onClick = back) { Text("Geri dön") } }
        }

        state.errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        when {
            state.isLoading && state.applications.isEmpty() -> CircularProgressIndicator()
            !state.isLoading && state.applications.isEmpty() && state.errorMessage == null ->
                Text("Henüz bir etkinliğe başvurmadınız.", style = MaterialTheme.typography.bodyLarge)
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(state.applications, key = { it.id }) { application ->
                ApplicationCard(application, onClick = { onEventClick(application.eventId) })
            }
        }
    }
}

@Composable
private fun ApplicationCard(application: MyApplicationDto, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(application.event?.name ?: "Etkinlik", style = MaterialTheme.typography.titleMedium)
            application.event?.let { event ->
                Text(formatEventDate(event.startAt), style = MaterialTheme.typography.bodyMedium)
            }
            Text("Durum: ${application.status.label()}", style = MaterialTheme.typography.bodySmall)
            OutlinedButton(onClick = onClick) { Text("Etkinliğe git") }
        }
    }
}
