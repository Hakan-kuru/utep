package com.hakankuru.utep_android.features.events.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.hakankuru.utep_android.features.events.data.ApplicationTypeDto
import com.hakankuru.utep_android.features.events.data.EventTypeDto

@Composable
fun NewEventScreen(
    viewModel: NewEventViewModel,
    onBack: () -> Unit,
    onPublished: () -> Unit,
) {
    val state by viewModel.state.collectAsState()
    val form = state.form
    val errors = state.errors

    LaunchedEffect(state.published) {
        if (state.published) onPublished()
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text("Yeni etkinlik", style = MaterialTheme.typography.headlineMedium)
            Text(
                "Etkinlik oluşturulduğunda hemen yayınlanır.",
                style = MaterialTheme.typography.bodyMedium,
            )
            OutlinedButton(onClick = onBack, enabled = !state.isSubmitting) { Text("Geri dön") }
        }

        item { SectionTitle("Temel bilgiler") }
        item {
            FormText(
                label = "Etkinlik adı",
                value = form.name,
                error = errors[EventField.NAME],
                enabled = !state.isSubmitting,
                onChange = { value -> viewModel.edit { it.copy(name = value) } },
                singleLine = true,
            )
        }
        item {
            FormText(
                label = "Açıklama (isteğe bağlı)",
                value = form.description,
                error = errors[EventField.DESCRIPTION],
                enabled = !state.isSubmitting,
                onChange = { value -> viewModel.edit { it.copy(description = value) } },
            )
        }
        item {
            FormText(
                label = "Görsel bağlantısı (isteğe bağlı)",
                value = form.image,
                error = errors[EventField.IMAGE],
                enabled = !state.isSubmitting,
                onChange = { value -> viewModel.edit { it.copy(image = value) } },
                singleLine = true,
            )
        }

        item { SectionTitle("Tür ve konum") }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                EventTypeDto.entries.forEach { type ->
                    FilterChip(
                        selected = form.eventType == type,
                        onClick = { viewModel.edit { it.copy(eventType = type) } },
                        enabled = !state.isSubmitting,
                        label = { Text(type.label()) },
                    )
                }
            }
        }
        item {
            when (form.eventType) {
                EventTypeDto.PHYSICAL -> FormText(
                    label = "Konum",
                    value = form.location,
                    error = errors[EventField.LOCATION],
                    enabled = !state.isSubmitting,
                    onChange = { value -> viewModel.edit { it.copy(location = value) } },
                    singleLine = true,
                )
                EventTypeDto.ONLINE -> FormText(
                    label = "Bağlantı (https://...)",
                    value = form.onlineLink,
                    error = errors[EventField.ONLINE_LINK],
                    enabled = !state.isSubmitting,
                    onChange = { value -> viewModel.edit { it.copy(onlineLink = value) } },
                    singleLine = true,
                )
            }
        }

        item { SectionTitle("Etkinlik zamanı ($EVENT_DATE_HINT)") }
        item {
            FormText(
                label = "Başlangıç",
                value = form.startAt,
                error = errors[EventField.START],
                enabled = !state.isSubmitting,
                onChange = { value -> viewModel.edit { it.copy(startAt = value) } },
                singleLine = true,
                hint = EVENT_DATE_HINT,
            )
        }
        item {
            FormText(
                label = "Bitiş",
                value = form.endAt,
                error = errors[EventField.END],
                enabled = !state.isSubmitting,
                onChange = { value -> viewModel.edit { it.copy(endAt = value) } },
                singleLine = true,
                hint = EVENT_DATE_HINT,
            )
        }

        item { SectionTitle("Başvuru") }
        item {
            FormText(
                label = "Başvuru başlangıcı",
                value = form.applicationStartAt,
                error = errors[EventField.APPLICATION_START],
                enabled = !state.isSubmitting,
                onChange = { value -> viewModel.edit { it.copy(applicationStartAt = value) } },
                singleLine = true,
                hint = EVENT_DATE_HINT,
            )
        }
        item {
            FormText(
                label = "Başvuru bitişi",
                value = form.applicationEndAt,
                error = errors[EventField.APPLICATION_END],
                enabled = !state.isSubmitting,
                onChange = { value -> viewModel.edit { it.copy(applicationEndAt = value) } },
                singleLine = true,
                hint = EVENT_DATE_HINT,
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ApplicationTypeDto.entries.forEach { type ->
                    FilterChip(
                        selected = form.applicationType == type,
                        onClick = { viewModel.edit { it.copy(applicationType = type) } },
                        enabled = !state.isSubmitting,
                        label = { Text(type.label()) },
                    )
                }
            }
        }
        item {
            FormText(
                label = "Kapasite (boş bırakılırsa sınırsız)",
                value = form.capacity,
                error = errors[EventField.CAPACITY],
                enabled = !state.isSubmitting,
                onChange = { value -> viewModel.edit { it.copy(capacity = value) } },
                singleLine = true,
            )
        }

        state.errorMessage?.let { message ->
            item { Text(message, color = MaterialTheme.colorScheme.error) }
        }

        item {
            if (state.isSubmitting) CircularProgressIndicator()
            Button(
                onClick = viewModel::submit,
                enabled = !state.isSubmitting && !state.published,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Etkinliği yayınla")
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
}

@Composable
private fun FormText(
    label: String,
    value: String,
    error: String?,
    enabled: Boolean,
    onChange: (String) -> Unit,
    singleLine: Boolean = false,
    hint: String? = null,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        isError = error != null,
        supportingText = (error ?: hint)?.let { { Text(it) } },
        singleLine = singleLine,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth(),
    )
}


private fun ApplicationTypeDto.label(): String = when (this) {
    ApplicationTypeDto.PUBLIC -> "Herkese açık (anında kabul)"
    ApplicationTypeDto.APPROVAL_REQUIRED -> "Yönetici onaylı"
}
