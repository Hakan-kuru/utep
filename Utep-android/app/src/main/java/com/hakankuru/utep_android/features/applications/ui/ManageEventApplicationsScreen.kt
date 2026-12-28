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
import com.hakankuru.utep_android.features.applications.data.ManagerApplicationDto

@Composable
fun ManageEventApplicationsScreen(
    viewModel: ManageEventApplicationsViewModel,
    onBack: () -> Unit,
) {
    val state by viewModel.state.collectAsState()
    val event = state.event
    val waitlistAllowed = event?.let { isWaitlistAllowed(it.applicationType, it.capacity) } ?: false

    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Başvurular", style = MaterialTheme.typography.headlineMedium)
        event?.let { Text(it.name, style = MaterialTheme.typography.titleMedium) }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = viewModel::refresh, enabled = !state.isLoading && state.actingOn == null) {
                Text("Yenile")
            }
            OutlinedButton(onClick = onBack) { Text("Geri dön") }
        }

        state.errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        state.actionMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        when {
            state.isLoading && state.applications.isEmpty() -> CircularProgressIndicator()
            !state.isLoading && state.applications.isEmpty() && state.errorMessage == null ->
                Text("Bu etkinliğe henüz başvuru yok.", style = MaterialTheme.typography.bodyLarge)
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(state.applications, key = { it.id }) { application ->
                ApplicantCard(
                    application = application,
                    waitlistAllowed = waitlistAllowed,
                    busy = state.actingOn != null,
                    onAccept = { viewModel.accept(application.id) },
                    onReject = { viewModel.reject(application.id) },
                    onWaitlist = { viewModel.waitlist(application.id) },
                )
            }
        }
    }
}

@Composable
private fun ApplicantCard(
    application: ManagerApplicationDto,
    waitlistAllowed: Boolean,
    busy: Boolean,
    onAccept: () -> Unit,
    onReject: () -> Unit,
    onWaitlist: () -> Unit,
) {
    val actions = availableManagerActions(application.status, waitlistAllowed)
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            val user = application.user
            Text(
                user?.let { "${it.firstName} ${it.lastName}" } ?: "Öğrenci",
                style = MaterialTheme.typography.titleMedium,
            )
            user?.studentNumber?.let { Text("Öğrenci no: $it", style = MaterialTheme.typography.bodySmall) }
            Text("Durum: ${application.status.label()}", style = MaterialTheme.typography.bodyMedium)

            if (actions.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    actions.forEach { action ->
                        OutlinedButton(
                            enabled = !busy,
                            onClick = when (action) {
                                ManagerAction.ACCEPT -> onAccept
                                ManagerAction.REJECT -> onReject
                                ManagerAction.WAITLIST -> onWaitlist
                            },
                        ) {
                            Text(action.label())
                        }
                    }
                }
            }
        }
    }
}

private fun ManagerAction.label(): String = when (this) {
    ManagerAction.ACCEPT -> "Kabul et"
    ManagerAction.REJECT -> "Reddet"
    ManagerAction.WAITLIST -> "Bekleme listesine al"
}
