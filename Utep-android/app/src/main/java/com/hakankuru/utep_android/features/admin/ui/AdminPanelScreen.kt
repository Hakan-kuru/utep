package com.hakankuru.utep_android.features.admin.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// Yönetim paneli: yalnızca ADMIN sistem rolü profilden açabilir; yetki yine backend'de kontrol edilir.
@Composable
fun AdminPanelScreen(
    onBack: () -> Unit,
    onClubApprovalsClick: () -> Unit,
    onCreateClubClick: () -> Unit,
    onPresidencyClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Yönetim paneli", style = MaterialTheme.typography.headlineMedium)
        Button(onClick = onClubApprovalsClick, modifier = Modifier.fillMaxWidth()) {
            Text("Kulüp başvurularını yönet")
        }
        OutlinedButton(onClick = onPresidencyClick, modifier = Modifier.fillMaxWidth()) {
            Text("Başkanlık devirleri")
        }
        OutlinedButton(onClick = onCreateClubClick, modifier = Modifier.fillMaxWidth()) {
            Text("Kulüp aç")
        }
        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text("Geri dön")
        }
    }
}
