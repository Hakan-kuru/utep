package com.hakankuru.utep_android.features.auth.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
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
import androidx.compose.ui.unit.dp
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun ForgotPasswordScreen(
    onBack: () -> Unit,
    onCodeSent: (email: String) -> Unit,
    viewModel: ForgotPasswordViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Şifremi unuttum", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Hesabınıza kayıtlı, doğrulanmış e-posta adresini girin. Adres kayıtlıysa sıfırlama kodu gönderilir.",
            style = MaterialTheme.typography.bodyMedium,
        )
        OutlinedTextField(
            value = state.email,
            onValueChange = viewModel::onEmailChanged,
            label = { Text("E-posta") },
            singleLine = true,
            enabled = !state.isLoading,
            modifier = Modifier.fillMaxWidth(),
        )
        Button(
            onClick = viewModel::submit,
            enabled = !state.isLoading && state.email.isNotBlank(),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Kod gönder")
        }
        if (state.isLoading) CircularProgressIndicator()
        state.errorMessage?.let { Text(it, color = colorScheme.error) }
        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text("Girişe dön")
        }
    }

    state.sentTo?.let { email ->
        LaunchedEffect(email) {
            viewModel.consumeSent()
            onCodeSent(email)
        }
    }
}
