package com.hakankuru.utep_android.features.auth.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.hakankuru.utep_android.ui.components.AppCard
import com.hakankuru.utep_android.ui.components.BannerTone
import com.hakankuru.utep_android.ui.components.MessageBanner
import com.hakankuru.utep_android.ui.components.UtepScreen

// Profilden açılır. Doğrulama isteğe bağlıdır; bağlantı e-postayla gelir.
@Composable
fun EmailVerificationScreen(
    onBack: () -> Unit,
    onVerified: () -> Unit,
    viewModel: EmailVerificationViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()

    UtepScreen(
        title = "E-posta doğrulama",
        subtitle = state.email,
        onBack = onBack,
    ) {
        AppCard {
            if (state.verified) {
                Text("E-posta adresiniz doğrulanmış.", style = MaterialTheme.typography.titleMedium)
            } else {
                Text(
                    "Doğrulama bağlantısını e-postanıza gönderin, bağlantıya tıkladıktan sonra aşağıdan kontrol edin.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }

        if (!state.verified) {
            Button(
                onClick = viewModel::sendLink,
                enabled = !state.isLoading,
                modifier = Modifier.fillMaxWidth().height(52.dp),
            ) { Text("Doğrulama bağlantısı gönder") }

            OutlinedButton(
                onClick = viewModel::checkVerified,
                enabled = !state.isLoading,
                modifier = Modifier.fillMaxWidth().height(52.dp),
            ) { Text("Bağlantıya tıkladım, kontrol et") }
        }

        if (state.isLoading) CircularProgressIndicator(modifier = Modifier.size(28.dp))
        state.infoMessage?.let { MessageBanner(it, BannerTone.INFO) }
        state.errorMessage?.let { MessageBanner(it, BannerTone.ERROR) }
    }

    if (state.verifiedNow) {
        LaunchedEffect(Unit) { onVerified() }
    }
}
