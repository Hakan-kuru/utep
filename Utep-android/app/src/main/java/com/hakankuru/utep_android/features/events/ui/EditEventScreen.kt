package com.hakankuru.utep_android.features.events.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.hakankuru.utep_android.features.events.data.ApplicationTypeDto
import com.hakankuru.utep_android.features.events.data.EventTypeDto
import com.hakankuru.utep_android.features.events.data.parseIsoInstant
import java.time.Instant

// Tarih ve başvuru türü bu ekranda düzenlenmez; kontenjan başvuru başlamadan azaltılabilir.
@Composable
fun EditEventScreen(
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: EditEventViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()
    val event = state.event

    LaunchedEffect(state.saved) { if (state.saved) onSaved() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Etkinliği düzenle", style = MaterialTheme.typography.headlineMedium)
        event?.let { Text(it.name, style = MaterialTheme.typography.titleMedium) }

        when {
            state.isLoading -> CircularProgressIndicator()
            state.loadError != null -> {
                Text(state.loadError.orEmpty(), color = MaterialTheme.colorScheme.error)
                OutlinedButton(onClick = viewModel::retry, modifier = Modifier.fillMaxWidth()) { Text("Tekrar dene") }
            }
            event != null -> {
                OutlinedTextField(
                    value = state.description,
                    onValueChange = viewModel::onDescriptionChanged,
                    label = { Text("Açıklama") },
                    enabled = !state.isSaving,
                    modifier = Modifier.fillMaxWidth(),
                )

                if (event.eventType == EventTypeDto.PHYSICAL) {
                    OutlinedTextField(
                        value = state.location,
                        onValueChange = viewModel::onLocationChanged,
                        label = { Text("Konum") },
                        singleLine = true,
                        enabled = !state.isSaving,
                        modifier = Modifier.fillMaxWidth(),
                    )
                } else {
                    OutlinedTextField(
                        value = state.onlineLink,
                        onValueChange = viewModel::onOnlineLinkChanged,
                        label = { Text("Çevrim içi bağlantı") },
                        singleLine = true,
                        enabled = !state.isSaving,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                OutlinedTextField(
                    value = state.capacity,
                    onValueChange = viewModel::onCapacityChanged,
                    label = { Text("Kontenjan (boş bırakılırsa değişmez)") },
                    singleLine = true,
                    enabled = !state.isSaving,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                )

                val applicationsOpen = parseIsoInstant(event.applicationStartAt)?.let { !Instant.now().isBefore(it) } ?: false
                Text("Başvuru türü" + if (applicationsOpen) " (başvuru başladığı için kilitli)" else "", style = MaterialTheme.typography.bodyMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ApplicationTypeOption("Herkese açık", state.applicationType == ApplicationTypeDto.PUBLIC, !applicationsOpen && !state.isSaving) {
                        viewModel.onApplicationTypeChanged(ApplicationTypeDto.PUBLIC)
                    }
                    ApplicationTypeOption("Onay gerekli", state.applicationType == ApplicationTypeDto.APPROVAL_REQUIRED, !applicationsOpen && !state.isSaving) {
                        viewModel.onApplicationTypeChanged(ApplicationTypeDto.APPROVAL_REQUIRED)
                    }
                }

                Text("Tarihler (" + EVENT_DATE_HINT + ")", style = MaterialTheme.typography.bodySmall)
                DateField("Başvuru başlangıcı", state.applicationStartAt, viewModel::onApplicationStartAtChanged, state.isSaving)
                DateField("Başvuru bitişi", state.applicationEndAt, viewModel::onApplicationEndAtChanged, state.isSaving)
                DateField("Etkinlik başlangıcı", state.startAt, viewModel::onStartAtChanged, state.isSaving)
                DateField("Etkinlik bitişi", state.endAt, viewModel::onEndAtChanged, state.isSaving)

                state.formError?.let { Text(it, color = MaterialTheme.colorScheme.error) }

                Button(
                    onClick = viewModel::save,
                    enabled = !state.isSaving,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    if (state.isSaving) {
                        CircularProgressIndicator(modifier = Modifier.padding(2.dp), strokeWidth = 2.dp)
                    } else {
                        Text("Kaydet")
                    }
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onBack, enabled = !state.isSaving) { Text("Vazgeç") }
        }
    }
}

@Composable
private fun ApplicationTypeOption(label: String, selected: Boolean, enabled: Boolean, onClick: () -> Unit) {
    if (selected) {
        Button(onClick = onClick, enabled = enabled) { Text(label) }
    } else {
        OutlinedButton(onClick = onClick, enabled = enabled) { Text(label) }
    }
}

@Composable
private fun DateField(label: String, value: String, onChange: (String) -> Unit, disabled: Boolean) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        singleLine = true,
        enabled = !disabled,
        modifier = Modifier.fillMaxWidth(),
    )
}
