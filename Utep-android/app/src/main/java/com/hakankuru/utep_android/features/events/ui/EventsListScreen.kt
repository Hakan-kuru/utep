package com.hakankuru.utep_android.features.events.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.hakankuru.utep_android.features.events.data.EventDto
import com.hakankuru.utep_android.features.events.data.EventTypeDto
import com.hakankuru.utep_android.features.events.data.formatEventDate
import com.hakankuru.utep_android.ui.components.AppCard
import com.hakankuru.utep_android.ui.components.BannerTone
import com.hakankuru.utep_android.ui.components.ChipTone
import com.hakankuru.utep_android.ui.components.EmptyState
import com.hakankuru.utep_android.ui.components.LoadingBlock
import com.hakankuru.utep_android.ui.components.MessageBanner
import com.hakankuru.utep_android.ui.components.StatusChip
import com.hakankuru.utep_android.ui.components.UtepScreen
import com.hakankuru.utep_android.ui.theme.Spacing

// Ana sekmedeki yaklaşan etkinlik listesi. Kart tıklanabilir; ayrı "Detay" düğmesi yok.
@Composable
fun EventsListScreen(
    viewModel: EventsListViewModel,
    onBack: (() -> Unit)? = null,
    onEventClick: (eventId: String) -> Unit,
) {
    val state by viewModel.state.collectAsState()

    UtepScreen(
        title = "Yaklaşan etkinlikler",
        scrollable = false,
        actions = {
            IconButton(onClick = viewModel::refresh, enabled = !state.isLoading) {
                Icon(Icons.Filled.Refresh, contentDescription = "Yenile")
            }
        },
    ) {
        state.errorMessage?.let { MessageBanner(it, BannerTone.ERROR) }

        when {
            state.isLoading && state.events.isEmpty() -> LoadingBlock()
            !state.isLoading && state.events.isEmpty() && state.errorMessage == null ->
                EmptyState(title = "Yaklaşan etkinlik yok", message = "Yeni etkinlikler yayınlandığında burada görünecek.")
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
            items(state.events, key = { it.id }) { event ->
                EventCard(event = event, onClick = { onEventClick(event.id) })
            }
        }
    }
}

@Composable
private fun EventCard(event: EventDto, onClick: () -> Unit) {
    AppCard(modifier = Modifier.clickable(onClick = onClick)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                formatEventDate(event.startAt),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f),
            )
            StatusChip(
                text = when (event.eventType) {
                    EventTypeDto.PHYSICAL -> "Fiziksel"
                    EventTypeDto.ONLINE -> "Çevrim içi"
                },
                tone = ChipTone.NEUTRAL,
            )
        }
        Text(event.name, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
        Text(
            when (event.eventType) {
                EventTypeDto.PHYSICAL -> event.location ?: "Konum belirtilmedi"
                EventTypeDto.ONLINE -> "Bağlantı başvuru sonrası paylaşılır"
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
