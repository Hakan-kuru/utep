package com.hakankuru.utep_android.features.clubs.ui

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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ClubApplicationScreen(
    viewModel: ClubApplicationViewModel,
    onBack: () -> Unit,
) {
    val state by viewModel.state.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Kulüp başvurusu", style = MaterialTheme.typography.headlineMedium)

        if (state.submitted) {
            Text(
                "Başvurunuz alındı. Yönetici onayladıktan sonra kulübünüz aktif olacak.",
                style = MaterialTheme.typography.bodyLarge,
            )
            Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                Text("Geri dön")
            }
            return@Column
        }

        Text(
            "Başvuruyu siz yaparsınız ve kulübün temsilcisi siz olursunuz. Yönetici onayından sonra kulüp aktif olur.",
            style = MaterialTheme.typography.bodyMedium,
        )

        OutlinedTextField(
            value = state.name,
            onValueChange = viewModel::onNameChanged,
            label = { Text("Kulüp adı") },
            singleLine = true,
            enabled = !state.isLoading,
            isError = state.nameError != null,
            supportingText = state.nameError?.let { { Text(it) } },
            modifier = Modifier.fillMaxWidth(),
        )

        OutlinedTextField(
            value = state.description,
            onValueChange = viewModel::onDescriptionChanged,
            label = { Text("Açıklama (isteğe bağlı)") },
            enabled = !state.isLoading,
            isError = state.descriptionError != null,
            supportingText = state.descriptionError?.let { { Text(it) } },
            minLines = 3,
            modifier = Modifier.fillMaxWidth(),
        )

        state.errorMessage?.let { message ->
            Text(message, color = MaterialTheme.colorScheme.error)
        }

        Button(
            onClick = viewModel::submit,
            enabled = state.canSubmit,
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(modifier = Modifier.padding(2.dp), strokeWidth = 2.dp)
            } else {
                Text("Başvuruyu gönder")
            }
        }

        OutlinedButton(
            onClick = onBack,
            enabled = !state.isLoading,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Vazgeç")
        }
    }
}
