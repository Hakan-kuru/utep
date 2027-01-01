package com.hakankuru.utep_android.features.events.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.hakankuru.utep_android.features.applications.ui.label
import com.hakankuru.utep_android.features.events.data.ApplicationTypeDto
import com.hakankuru.utep_android.features.events.data.EventDto
import com.hakankuru.utep_android.features.events.data.EventTypeDto
import com.hakankuru.utep_android.features.events.data.MyAttendanceStatusDto
import com.hakankuru.utep_android.features.events.data.formatEventDate
import com.hakankuru.utep_android.ui.components.AppCard
import com.hakankuru.utep_android.ui.components.BannerTone
import com.hakankuru.utep_android.ui.components.ChipTone
import com.hakankuru.utep_android.ui.components.LoadingBlock
import com.hakankuru.utep_android.ui.components.MessageBanner
import com.hakankuru.utep_android.ui.components.StatusChip
import com.hakankuru.utep_android.ui.components.UtepScreen
import com.hakankuru.utep_android.ui.theme.Spacing
import java.time.Instant

@Composable
fun EventDetailScreen(
    viewModel: EventDetailViewModel,
    onBack: () -> Unit,
) {
    val state by viewModel.state.collectAsState()

    UtepScreen(
        title = state.event?.name ?: "Etkinlik",
        onBack = onBack,
    ) {
        if (state.isLoading && state.event == null) LoadingBlock()
        state.errorMessage?.let { MessageBanner(it, BannerTone.ERROR) }

        state.event?.let { event ->
            EventContent(event)
            ApplicationSection(
                event = event,
                isActing = state.isActing,
                actionMessage = state.actionMessage,
                onApply = viewModel::apply,
                onWithdraw = viewModel::withdraw,
            )
        }
    }
}

@Composable
private fun EventContent(event: EventDto) {
    AppCard {
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            StatusChip(
                text = when (event.eventType) {
                    EventTypeDto.PHYSICAL -> "Fiziksel"
                    EventTypeDto.ONLINE -> "Çevrim içi"
                },
                tone = ChipTone.PRIMARY,
            )
            event.capacity?.let { StatusChip("Kontenjan $it", ChipTone.NEUTRAL) }
        }
        event.description?.let {
            Text(it, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
        }
    }

    AppCard {
        InfoRow("Başlangıç", formatEventDate(event.startAt))
        InfoRow("Bitiş", formatEventDate(event.endAt))
        InfoRow(
            "Konum",
            when (event.eventType) {
                EventTypeDto.PHYSICAL -> event.location ?: "Belirtilmedi"
                EventTypeDto.ONLINE -> "Çevrim içi"
            },
        )
        // Bağlantı yalnızca kabul edilmiş öğrencilere ve yöneticilere gelir.
        event.onlineLink?.let { InfoRow("Bağlantı", it) }
    }

    AppCard {
        InfoRow("Başvuru", "${formatEventDate(event.applicationStartAt)} - ${formatEventDate(event.applicationEndAt)}")
        Text(
            when (event.applicationType) {
                ApplicationTypeDto.PUBLIC -> "Başvurular anında kabul edilir."
                ApplicationTypeDto.APPROVAL_REQUIRED -> "Başvurular yönetici onayıyla kesinleşir."
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun ApplicationSection(
    event: EventDto,
    isActing: Boolean,
    actionMessage: String?,
    onApply: () -> Unit,
    onWithdraw: () -> Unit,
) {
    // Kararı sunucu verir; burada yalnızca gereksiz denemeler gizlenir.
    val action = event.applyAction(Instant.now())

    AppCard {
        event.applicationStatus?.let {
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                Text("Başvurunuz", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                StatusChip(it.label(), ChipTone.PRIMARY)
            }
        }
        event.attendanceStatus?.let {
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                Text("Yoklama", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                StatusChip(
                    it.label(),
                    if (it == MyAttendanceStatusDto.ATTENDED) ChipTone.SUCCESS else ChipTone.WARNING,
                )
            }
        }

        when (action) {
            ApplyAction.APPLY -> Button(
                onClick = onApply,
                enabled = !isActing,
                modifier = Modifier.fillMaxWidth().height(52.dp),
            ) { Text("Etkinliğe başvur") }
            ApplyAction.WITHDRAW -> OutlinedButton(
                onClick = onWithdraw,
                enabled = !isActing,
                modifier = Modifier.fillMaxWidth().height(52.dp),
            ) { Text("Başvuruyu geri çek") }
            ApplyAction.NONE -> Unit
        }

        if (isActing) LoadingBlock()
        actionMessage?.let { MessageBanner(it, BannerTone.ERROR) }
    }
}

private fun MyAttendanceStatusDto.label(): String = when (this) {
    MyAttendanceStatusDto.ATTENDED -> "katıldı"
    MyAttendanceStatusDto.NOT_ATTENDED -> "katılmadı"
}
