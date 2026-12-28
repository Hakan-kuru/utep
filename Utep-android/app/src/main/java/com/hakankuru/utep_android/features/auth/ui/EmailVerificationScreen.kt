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
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.material3.MaterialTheme.colorScheme

// Profilden açılır. Hesap giriş yapmış durumdadır; doğrulama isteğe bağlıdır.
@Composable
fun EmailVerificationScreen(
    onBack: () -> Unit,
    viewModel: EmailVerificationViewModel = hiltViewModel(),
    onVerified: () -> Unit,
) {
    val state by viewModel.state.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("E-posta doğrulama", style = MaterialTheme.typography.headlineMedium)
        Text(state.email, style = MaterialTheme.typography.bodyMedium)

        if (state.verified) {
            Text("E-posta adresiniz doğrulanmış.", style = MaterialTheme.typography.bodyLarge)
        } else {
            Button(
                onClick = viewModel::requestCode,
                enabled = !state.isLoading,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(if (state.codeRequested) "Kodu yeniden gönder" else "Doğrulama kodu gönder")
            }

            if (state.codeRequested) {
                OutlinedTextField(
                    value = state.code,
                    onValueChange = viewModel::onCodeChanged,
                    label = { Text("6 haneli kod") },
                    singleLine = true,
                    enabled = !state.isLoading,
                    modifier = Modifier.fillMaxWidth(),
                )
                Button(
                    onClick = viewModel::confirm,
                    enabled = !state.isLoading && state.code.length == 6,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Doğrula")
                }
            }
        }

        if (state.isLoading) CircularProgressIndicator()
        state.infoMessage?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
        state.errorMessage?.let { Text(it, color = colorScheme.error, style = MaterialTheme.typography.bodyMedium) }

        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text("Geri dön")
        }
    }

    if (state.verifiedNow) {
        LaunchedEffect(Unit) { onVerified() }
    }
}
