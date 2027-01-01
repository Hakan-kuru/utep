package com.hakankuru.utep_android.features.auth.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.hakankuru.utep_android.ui.components.BannerTone
import com.hakankuru.utep_android.ui.components.MessageBanner
import com.hakankuru.utep_android.ui.components.UtepScreen

@Composable
fun ForgotPasswordScreen(
    onBack: () -> Unit,
    viewModel: ForgotPasswordViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()

    UtepScreen(
        title = "Şifremi unuttum",
        subtitle = "Kayıtlı e-posta adresinize sıfırlama bağlantısı göndereceğiz",
        onBack = onBack,
    ) {
        OutlinedTextField(
            value = state.email,
            onValueChange = viewModel::onEmailChanged,
            label = { Text("E-posta") },
            singleLine = true,
            enabled = !state.isLoading && !state.sent,
            modifier = Modifier.fillMaxWidth(),
        )

        if (state.sent) {
            MessageBanner(
                "Adres kayıtlıysa sıfırlama bağlantısı gönderildi. E-postanızı kontrol edin.",
                BannerTone.SUCCESS,
            )
        } else {
            Button(
                onClick = viewModel::submit,
                enabled = !state.isLoading && state.email.isNotBlank(),
                modifier = Modifier.fillMaxWidth().height(52.dp),
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                } else {
                    Text("Bağlantı gönder")
                }
            }
        }

        state.errorMessage?.let { MessageBanner(it, BannerTone.ERROR) }

        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text("Girişe dön")
        }
    }
}
