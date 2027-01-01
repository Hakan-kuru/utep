package com.hakankuru.utep_android.features.attendance.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import com.hakankuru.utep_android.core.qr.qrBitmap
import com.hakankuru.utep_android.features.attendance.data.EventAttendanceDto
import com.hakankuru.utep_android.features.events.data.MyAttendanceStatusDto

@Composable
fun ManageEventAttendanceScreen(
    viewModel: ManageEventAttendanceViewModel,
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
        Text("Yoklama", style = MaterialTheme.typography.headlineMedium)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = viewModel::refresh, enabled = !state.isLoading && state.actingOn == null) {
                Text("Yenile")
            }
            OutlinedButton(onClick = onBack) { Text("Geri dön") }
        }

        // Öğrenciler bu kodu okutur. Kod 15 saniyede bir yenilenir.
        state.qrToken?.let { token ->
            val bitmap = remember(token) { qrBitmap(token).asImageBitmap() }
            Image(
                bitmap = bitmap,
                contentDescription = "Yoklama QR kodu",
                modifier = Modifier.size(240.dp),
            )
        }
        state.qrMessage?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }

        state.errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        state.actionMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        when {
            state.isLoading && state.items.isEmpty() -> CircularProgressIndicator()
            !state.isLoading && state.items.isEmpty() && state.errorMessage == null ->
                Text("Yoklama listesi boş.", style = MaterialTheme.typography.bodyLarge)
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(state.items, key = { it.id }) { item ->
                AttendeeCard(
                    item = item,
                    busy = state.actingOn != null,
                    onAttended = { viewModel.markAttended(item.id) },
                    onNotAttended = { viewModel.markNotAttended(item.id) },
                )
            }
        }
    }
}

@Composable
private fun AttendeeCard(
    item: EventAttendanceDto,
    busy: Boolean,
    onAttended: () -> Unit,
    onNotAttended: () -> Unit,
) {
    val user = item.application.user
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("${user.firstName} ${user.lastName}", style = MaterialTheme.typography.titleMedium)
            Text("Öğrenci no: ${user.studentNumber}", style = MaterialTheme.typography.bodyMedium)
            Text(attendanceLabel(item.status), style = MaterialTheme.typography.bodyMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onAttended,
                    enabled = !busy && item.status != MyAttendanceStatusDto.ATTENDED,
                ) { Text("Katıldı") }
                OutlinedButton(
                    onClick = onNotAttended,
                    enabled = !busy && item.status != MyAttendanceStatusDto.NOT_ATTENDED,
                ) { Text("Katılmadı") }
            }
        }
    }
}
