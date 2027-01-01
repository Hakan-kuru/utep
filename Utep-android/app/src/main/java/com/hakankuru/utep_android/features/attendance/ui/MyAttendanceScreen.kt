package com.hakankuru.utep_android.features.attendance.ui

import android.app.Activity
import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.hakankuru.utep_android.core.qr.scanQr
import com.hakankuru.utep_android.features.attendance.data.MyAttendanceDto
import com.hakankuru.utep_android.features.events.data.MyAttendanceStatusDto

@Composable
fun MyAttendanceScreen(
    viewModel: MyAttendanceViewModel,
    onBack: () -> Unit,
) {
    val state by viewModel.state.collectAsState()
    val activity = LocalContext.current as? Activity

    // Kamera izni tarama öncesinde istenir. Reddedilirse tarama açılmaz ve bir mesaj gösterilir.
    val cameraPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            activity?.let { scanQr(it, viewModel::onScanned, viewModel::onScanFailed) }
        } else {
            viewModel.onCameraDenied()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Yoklamalarım", style = MaterialTheme.typography.headlineMedium)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { cameraPermission.launch(Manifest.permission.CAMERA) },
                enabled = !state.scanning && activity != null,
            ) {
                Text("QR tara")
            }
            OutlinedButton(onClick = viewModel::refresh, enabled = !state.isLoading) {
                Text("Yenile")
            }
            OutlinedButton(onClick = onBack) { Text("Geri dön") }
        }

        if (state.scanning) CircularProgressIndicator()
        state.scanMessage?.let { Text(it, style = MaterialTheme.typography.bodyLarge) }
        state.errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        when {
            state.isLoading && state.items.isEmpty() -> CircularProgressIndicator()
            !state.isLoading && state.items.isEmpty() && state.errorMessage == null ->
                Text("Henüz yoklama kaydınız yok.", style = MaterialTheme.typography.bodyLarge)
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(state.items, key = { it.id }) { item -> AttendanceCard(item) }
        }
    }
}

@Composable
private fun AttendanceCard(item: MyAttendanceDto) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(item.application.event.name, style = MaterialTheme.typography.titleMedium)
            Text(
                attendanceLabel(item.status),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

// Yoklama henüz alınmadıysa etkinlik bitene kadar boş görünür.
internal fun attendanceLabel(status: MyAttendanceStatusDto?): String = when (status) {
    MyAttendanceStatusDto.ATTENDED -> "Katıldınız"
    MyAttendanceStatusDto.NOT_ATTENDED -> "Katılmadınız"
    null -> "Yoklama bekleniyor"
}
