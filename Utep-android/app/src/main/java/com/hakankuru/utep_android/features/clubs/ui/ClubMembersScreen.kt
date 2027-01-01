package com.hakankuru.utep_android.features.clubs.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.hakankuru.utep_android.features.clubs.data.ClubMemberDto
import com.hakankuru.utep_android.features.clubs.data.ClubRoleDto
import com.hakankuru.utep_android.features.clubs.data.MemberCandidateDto
import com.hakankuru.utep_android.ui.components.AppCard
import com.hakankuru.utep_android.ui.components.BannerTone
import com.hakankuru.utep_android.ui.components.ChipTone
import com.hakankuru.utep_android.ui.components.EmptyState
import com.hakankuru.utep_android.ui.components.LoadingBlock
import com.hakankuru.utep_android.ui.components.MessageBanner
import com.hakankuru.utep_android.ui.components.SectionTitle
import com.hakankuru.utep_android.ui.components.StatusChip
import com.hakankuru.utep_android.ui.components.UtepScreen
import com.hakankuru.utep_android.ui.theme.Spacing

@Composable
fun ClubMembersScreen(
    viewModel: ClubMembersViewModel,
    onBack: () -> Unit,
) {
    val state by viewModel.state.collectAsState()
    val canManage = canManageMembers(viewModel.myRole)

    UtepScreen(title = "Kulüp üyeleri", subtitle = "${state.members.size} üye", onBack = onBack) {
        state.infoMessage?.let { MessageBanner(it, BannerTone.SUCCESS) }
        state.errorMessage?.let { MessageBanner(it, BannerTone.ERROR) }

        if (canManage) {
            SectionTitle("Üye ekle")
            AppCard {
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
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                ) { Text("Ara") }
            }

            state.candidates.forEach { candidate ->
                CandidateCard(
                    candidate = candidate,
                    actions = assignableRoles(viewModel.myRole, candidate),
                    enabled = !state.busy,
                    onAssign = { role -> viewModel.assign(candidate, role) },
                )
            }
        }

        SectionTitle("Mevcut üyeler")
        if (state.isLoading && state.members.isEmpty()) LoadingBlock()
        if (!state.isLoading && state.members.isEmpty() && state.errorMessage == null) {
            EmptyState(title = "Henüz üye yok")
        }
        state.members.forEach { member ->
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
    AppCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("${candidate.firstName} ${candidate.lastName}", style = MaterialTheme.typography.titleSmall)
                candidate.studentNumber?.let {
                    Text("No $it", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            candidate.clubRole?.let { StatusChip(it.label(), it.tone()) }
                ?: StatusChip("Üye değil", ChipTone.NEUTRAL)
        }
        if (actions.isNotEmpty()) {
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                actions.forEach { role ->
                    OutlinedButton(onClick = { onAssign(role) }, enabled = enabled) {
                        Text(if (role == ClubRoleDto.VICE_PRESIDENT) "Yardımcı yap" else "Yönetici yap")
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
    AppCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("${member.user.firstName} ${member.user.lastName}", style = MaterialTheme.typography.titleSmall)
                StatusChip(member.role.label(), member.role.tone())
            }
            if (canRemove) {
                OutlinedButton(onClick = onRemove, enabled = enabled) { Text("Çıkar") }
            }
        }
    }
}

private fun ClubRoleDto.label(): String = when (this) {
    ClubRoleDto.PRESIDENT -> "Başkan"
    ClubRoleDto.VICE_PRESIDENT -> "Başkan yardımcısı"
    ClubRoleDto.MANAGER -> "Yönetici"
}

private fun ClubRoleDto.tone(): ChipTone = when (this) {
    ClubRoleDto.PRESIDENT -> ChipTone.PRIMARY
    ClubRoleDto.VICE_PRESIDENT -> ChipTone.SUCCESS
    ClubRoleDto.MANAGER -> ChipTone.NEUTRAL
}
