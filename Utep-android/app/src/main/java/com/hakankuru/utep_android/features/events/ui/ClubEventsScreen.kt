package com.hakankuru.utep_android.features.events.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.hakankuru.utep_android.features.events.data.EventDto
import com.hakankuru.utep_android.features.events.data.EventStatusDto
import com.hakankuru.utep_android.features.events.data.EventTypeDto
import com.hakankuru.utep_android.features.events.data.formatEventDate
import com.hakankuru.utep_android.ui.components.ActionRow
import com.hakankuru.utep_android.ui.components.AppCard
import com.hakankuru.utep_android.ui.components.BannerTone
import com.hakankuru.utep_android.ui.components.ChipTone
import com.hakankuru.utep_android.ui.components.EmptyState
import com.hakankuru.utep_android.ui.components.LoadingBlock
import com.hakankuru.utep_android.ui.components.MessageBanner
import com.hakankuru.utep_android.ui.components.StatusChip
import com.hakankuru.utep_android.ui.components.UtepScreen

@Composable
fun ClubEventsScreen(
    viewModel: ClubEventsViewModel,
    onBack: () -> Unit,
    onNewEventClick: () -> Unit,
    onManageEventClick: (eventId: String) -> Unit,
) {
    val state by viewModel.state.collectAsState()

    UtepScreen(
        title = "Kulüp etkinlikleri",
        subtitle = "${state.events.size} etkinlik",
        onBack = onBack,
        actions = {
            IconButton(onClick = viewModel::refresh, enabled = !state.isLoading) {
                Icon(Icons.Filled.Refresh, contentDescription = "Yenile")
            }
        },
    ) {
        Button(
            onClick = onNewEventClick,
            modifier = Modifier.fillMaxWidth().height(52.dp),
        ) {
            Icon(Icons.Filled.Add, contentDescription = null)
            Text("  Yeni etkinlik", style = MaterialTheme.typography.labelLarge)
        }

        state.errorMessage?.let { MessageBanner(it, BannerTone.ERROR) }

        if (state.isLoading && state.events.isEmpty()) LoadingBlock()
        if (!state.isLoading && state.events.isEmpty() && state.errorMessage == null) {
            EmptyState(title = "Henüz etkinlik yok", message = "İlk etkinliğinizi oluşturarak başlayın.")
        }

        state.events.forEach { event ->
            EventCard(event, onManageClick = { onManageEventClick(event.id) })
        }
    }
}

@Composable
private fun EventCard(event: EventDto, onManageClick: () -> Unit) {
    AppCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                formatEventDate(event.startAt),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f),
            )
            StatusChip(event.status.label(), event.status.tone())
        }
        Text(event.name, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
        StatusChip(event.eventType.label(), ChipTone.NEUTRAL)
        ActionRow(title = "Başvuruları yönet", subtitle = "Kabul, red ve yoklama", onClick = onManageClick)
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

private fun EventStatusDto.tone(): ChipTone = when (this) {
    EventStatusDto.PUBLISHED -> ChipTone.SUCCESS
    EventStatusDto.COMPLETED -> ChipTone.NEUTRAL
    EventStatusDto.CANCELLED -> ChipTone.ERROR
}
