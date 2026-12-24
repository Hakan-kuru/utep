package com.hakankuru.utep_android.features.admin.ui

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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.hakankuru.utep_android.features.admin.data.AdminUserDto

@Composable
fun AdminCreateClubScreen(
    viewModel: AdminCreateClubViewModel,
    onBack: () -> Unit,
) {
    val state by viewModel.state.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text("Kulüp aç", style = MaterialTheme.typography.headlineMedium)
            OutlinedButton(onClick = onBack) { Text("Geri dön") }
        }

        state.createdName?.let { name ->
            item {
                Text("$name kulübü açıldı ve başkanı atandı.", style = MaterialTheme.typography.bodyLarge)
            }
            return@LazyColumn
        }

        item {
            OutlinedTextField(
                value = state.name,
                onValueChange = viewModel::onNameChanged,
                label = { Text("Kulüp adı") },
                isError = state.nameError != null,
                supportingText = state.nameError?.let { { Text(it) } },
                singleLine = true,
                enabled = !state.isLoading,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        item {
            OutlinedTextField(
                value = state.description,
                onValueChange = viewModel::onDescriptionChanged,
                label = { Text("Açıklama (isteğe bağlı)") },
                enabled = !state.isLoading,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        item {
            Text("Başkan", style = MaterialTheme.typography.titleMedium)
            state.president?.let {
                Text("Seçili: ${it.firstName} ${it.lastName}", style = MaterialTheme.typography.bodyMedium)
            }
            state.presidentError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            OutlinedTextField(
                value = state.query,
                onValueChange = viewModel::onQueryChanged,
                label = { Text("Ad, soyad veya öğrenci no") },
                singleLine = true,
                enabled = !state.isLoading,
                modifier = Modifier.fillMaxWidth(),
            )
            Button(
                onClick = viewModel::search,
                enabled = !state.isLoading,
                modifier = Modifier.padding(top = 8.dp),
            ) {
                Text("Ara")
            }
        }

        items(state.results, key = { it.id }) { user ->
            UserCard(user = user, onSelect = { viewModel.selectPresident(user) })
        }

        state.errorMessage?.let { error -> item { Text(error, color = MaterialTheme.colorScheme.error) } }

        item {
            if (state.isLoading) CircularProgressIndicator()
            Button(
                onClick = viewModel::submit,
                enabled = state.canSubmit,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Kulübü aç")
            }
        }
    }
}

@Composable
private fun UserCard(user: AdminUserDto, onSelect: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("${user.firstName} ${user.lastName}", style = MaterialTheme.typography.titleMedium)
            user.studentNumber?.let { Text("Öğrenci no: $it", style = MaterialTheme.typography.bodySmall) }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onSelect) { Text("Başkan seç") }
            }
        }
    }
}
