package com.hakankuru.utep_android.features.events.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.hakankuru.utep_android.features.events.data.ApplicationTypeDto
import com.hakankuru.utep_android.features.events.data.EventDto
import com.hakankuru.utep_android.features.events.data.EventTypeDto
import com.hakankuru.utep_android.features.events.data.MyApplicationStatusDto
import com.hakankuru.utep_android.features.events.data.MyAttendanceStatusDto
import com.hakankuru.utep_android.features.events.data.formatEventDate
import java.time.Instant

@Composable
fun EventDetailScreen(
    viewModel: EventDetailViewModel,
    onBack: () -> Unit,
) {
    val state by viewModel.state.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        OutlinedButton(onClick = onBack) { Text("Geri dön") }

        if (state.isLoading && state.event == null) CircularProgressIndicator()
        state.errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }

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
    Text(event.name, style = MaterialTheme.typography.headlineMedium)
    event.description?.let { Text(it, style = MaterialTheme.typography.bodyLarge) }

    Text("Başlangıç: ${formatEventDate(event.startAt)}", style = MaterialTheme.typography.bodyMedium)
    Text("Bitiş: ${formatEventDate(event.endAt)}", style = MaterialTheme.typography.bodyMedium)

    when (event.eventType) {
        EventTypeDto.PHYSICAL -> Text("Konum: ${event.location ?: "belirtilmedi"}", style = MaterialTheme.typography.bodyMedium)
        EventTypeDto.ONLINE -> Text("Çevrim içi etkinlik", style = MaterialTheme.typography.bodyMedium)
    }
    // Bağlantı yalnızca kabul edilmiş öğrencilere ve yöneticilere gelir.
    event.onlineLink?.let { Text("Bağlantı: $it", style = MaterialTheme.typography.bodyMedium) }

    Text(
        "Başvuru: ${formatEventDate(event.applicationStartAt)} - ${formatEventDate(event.applicationEndAt)}",
        style = MaterialTheme.typography.bodyMedium,
    )
    Text(
        when (event.applicationType) {
            ApplicationTypeDto.PUBLIC -> "Başvurular anında kabul edilir"
            ApplicationTypeDto.APPROVAL_REQUIRED -> "Başvurular yönetici onayıyla kesinleşir"
        },
        style = MaterialTheme.typography.bodySmall,
    )
    event.capacity?.let { Text("Kontenjan: $it", style = MaterialTheme.typography.bodySmall) }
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

    event.applicationStatus?.let {
        Text("Başvurunuz: ${it.label()}", style = MaterialTheme.typography.bodyMedium)
    }
    event.attendanceStatus?.let {
        Text("Yoklama: ${it.label()}", style = MaterialTheme.typography.bodyMedium)
    }

    when (action) {
        ApplyAction.APPLY -> Button(
            onClick = onApply,
            enabled = !isActing,
            modifier = Modifier.fillMaxWidth(),
        ) { Text("Etkinliğe başvur") }
        ApplyAction.WITHDRAW -> OutlinedButton(
            onClick = onWithdraw,
            enabled = !isActing,
            modifier = Modifier.fillMaxWidth(),
        ) { Text("Başvuruyu geri çek") }
        ApplyAction.NONE -> Unit
    }

    if (isActing) CircularProgressIndicator()
    actionMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }
}

private fun MyApplicationStatusDto.label(): String = when (this) {
    MyApplicationStatusDto.PENDING -> "beklemede"
    MyApplicationStatusDto.ACCEPTED -> "kabul edildi"
    MyApplicationStatusDto.REJECTED -> "reddedildi"
    MyApplicationStatusDto.WAITLISTED -> "bekleme listesinde"
    MyApplicationStatusDto.WITHDRAWN -> "geri çekildi"
}

private fun MyAttendanceStatusDto.label(): String = when (this) {
    MyAttendanceStatusDto.ATTENDED -> "katıldı"
    MyAttendanceStatusDto.NOT_ATTENDED -> "katılmadı"
}
