package com.hakankuru.utep_android.features.clubs.ui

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
import com.hakankuru.utep_android.features.clubs.data.ClubMemberDto
import com.hakankuru.utep_android.features.clubs.data.ClubRoleDto
import com.hakankuru.utep_android.features.clubs.data.MemberCandidateDto

@Composable
fun ClubMembersScreen(
    viewModel: ClubMembersViewModel,
    onBack: () -> Unit,
) {
    val state by viewModel.state.collectAsState()
    val canManage = canManageMembers(viewModel.myRole)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text("Kulüp üyeleri", style = MaterialTheme.typography.headlineMedium)
            OutlinedButton(onClick = onBack) { Text("Geri dön") }
        }

        state.infoMessage?.let { info -> item { Text(info, style = MaterialTheme.typography.bodyMedium) } }
        state.errorMessage?.let { error ->
            item { Text(error, color = MaterialTheme.colorScheme.error) }
        }

        if (canManage) {
            item {
                Text("Üye ekle", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                    value = state.query,
                    onValueChange = viewModel::onQueryChanged,
                    label = { Text("Ad, soyad veya öğrenci no") },
                    singleLine = true,
                    enabled = !state.busy,
                    modifier = Modifier.fillMaxWidth(),
                )
                Button(
                    onClick = viewModel::search,
                    enabled = !state.busy && !state.isLoading,
                    modifier = Modifier.padding(top = 8.dp),
                ) {
                    Text("Ara")
                }
            }
            items(state.candidates, key = { "candidate-${it.id}" }) { candidate ->
                CandidateCard(
                    candidate = candidate,
                    actions = assignableRoles(viewModel.myRole, candidate),
                    enabled = !state.busy,
                    onAssign = { role -> viewModel.assign(candidate, role) },
                )
            }
        }

        item {
            if (state.isLoading && state.members.isEmpty()) CircularProgressIndicator()
            Text("Mevcut üyeler", style = MaterialTheme.typography.titleMedium)
        }

        items(state.members, key = { "member-${it.id}" }) { member ->
            MemberCard(
                member = member,
                canRemove = canManage && canRemove(viewModel.myRole, member.role),
                enabled = !state.busy,
                onRemove = { viewModel.remove(member) },
            )
        }
    }
}

@Composable
private fun CandidateCard(
    candidate: MemberCandidateDto,
    actions: List<ClubRoleDto>,
    enabled: Boolean,
    onAssign: (ClubRoleDto) -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("${candidate.firstName} ${candidate.lastName}", style = MaterialTheme.typography.titleMedium)
            candidate.studentNumber?.let { Text("Öğrenci no: $it", style = MaterialTheme.typography.bodySmall) }
            Text(
                candidate.clubRole?.let { "Mevcut rol: ${it.label()}" } ?: "Bu kulüpte üye değil",
                style = MaterialTheme.typography.bodyMedium,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                actions.forEach { role ->
                    OutlinedButton(onClick = { onAssign(role) }, enabled = enabled) {
                        Text(
                            if (role == ClubRoleDto.VICE_PRESIDENT) "Başkan yardımcısı yap" else "Yönetici yap",
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MemberCard(
    member: ClubMemberDto,
    canRemove: Boolean,
    enabled: Boolean,
    onRemove: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("${member.user.firstName} ${member.user.lastName}", style = MaterialTheme.typography.titleMedium)
            Text(member.role.label(), style = MaterialTheme.typography.bodyMedium)
            if (canRemove) {
                OutlinedButton(onClick = onRemove, enabled = enabled) {
                    Text("Çıkar")
                }
            }
        }
    }
}

private fun ClubRoleDto.label(): String = when (this) {
    ClubRoleDto.PRESIDENT -> "Başkan"
    ClubRoleDto.VICE_PRESIDENT -> "Başkan yardımcısı"
    ClubRoleDto.MANAGER -> "Yönetici"
}
