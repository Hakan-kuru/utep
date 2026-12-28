package com.hakankuru.utep_android.features.events.ui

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
import com.hakankuru.utep_android.features.events.data.EventDto
import com.hakankuru.utep_android.features.events.data.EventTypeDto
import com.hakankuru.utep_android.features.events.data.formatEventDate

@Composable
fun EventsListScreen(
    viewModel: EventsListViewModel,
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
        Text("Yaklaşan etkinlikler", style = MaterialTheme.typography.headlineMedium)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = viewModel::refresh, enabled = !state.isLoading) { Text("Yenile") }
            onBack?.let { back -> OutlinedButton(onClick = back) { Text("Geri dön") } }
        }

        state.errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        when {
            state.isLoading && state.events.isEmpty() -> CircularProgressIndicator()
            !state.isLoading && state.events.isEmpty() && state.errorMessage == null ->
                Text("Yaklaşan etkinlik yok.", style = MaterialTheme.typography.bodyLarge)
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(state.events, key = { it.id }) { event ->
                EventCard(event = event, onClick = { onEventClick(event.id) })
            }
        }
    }
}

@Composable
private fun EventCard(event: EventDto, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(event.name, style = MaterialTheme.typography.titleMedium)
            Text(formatEventDate(event.startAt), style = MaterialTheme.typography.bodyMedium)
            Text(
                when (event.eventType) {
                    EventTypeDto.PHYSICAL -> event.location ?: "Konum belirtilmedi"
                    EventTypeDto.ONLINE -> "Çevrim içi"
                },
                style = MaterialTheme.typography.bodySmall,
            )
            OutlinedButton(onClick = onClick) { Text("Detay") }
        }
    }
}
