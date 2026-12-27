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
import com.hakankuru.utep_android.features.events.data.EventDto
import com.hakankuru.utep_android.features.events.data.EventStatusDto
import com.hakankuru.utep_android.features.events.data.EventTypeDto
import com.hakankuru.utep_android.features.events.data.formatEventDate

@Composable
fun ClubEventsScreen(
    viewModel: ClubEventsViewModel,
    onBack: () -> Unit,
    onNewEventClick: () -> Unit,
    onManageEventClick: (eventId: String) -> Unit,
) {
    val state by viewModel.state.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Kulüp etkinlikleri", style = MaterialTheme.typography.headlineMedium)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onNewEventClick) { Text("Yeni etkinlik") }
            OutlinedButton(onClick = viewModel::refresh, enabled = !state.isLoading) { Text("Yenile") }
            OutlinedButton(onClick = onBack) { Text("Geri dön") }
        }

        state.errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        when {
            state.isLoading && state.events.isEmpty() -> CircularProgressIndicator()
            !state.isLoading && state.events.isEmpty() && state.errorMessage == null ->
                Text("Bu kulübün henüz etkinliği yok.", style = MaterialTheme.typography.bodyLarge)
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(state.events, key = { it.id }) { event ->
                EventCard(event, onManageClick = { onManageEventClick(event.id) })
            }
        }
    }
}

@Composable
private fun EventCard(event: EventDto, onManageClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(event.name, style = MaterialTheme.typography.titleMedium)
            Text(formatEventDate(event.startAt), style = MaterialTheme.typography.bodyMedium)
            Text(event.eventType.label(), style = MaterialTheme.typography.bodySmall)
            Text(event.status.label(), style = MaterialTheme.typography.bodySmall)
            OutlinedButton(onClick = onManageClick) { Text("Başvuruları yönet") }
        }
    }
}

internal fun EventTypeDto.label(): String = when (this) {
    EventTypeDto.PHYSICAL -> "Fiziksel"
    EventTypeDto.ONLINE -> "Online"
}

private fun EventStatusDto.label(): String = when (this) {
    EventStatusDto.PUBLISHED -> "Yayında"
    EventStatusDto.COMPLETED -> "Tamamlandı"
    EventStatusDto.CANCELLED -> "İptal edildi"
}
