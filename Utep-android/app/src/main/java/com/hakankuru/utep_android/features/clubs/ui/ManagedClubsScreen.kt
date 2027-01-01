package com.hakankuru.utep_android.features.clubs.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.hakankuru.utep_android.features.clubs.data.ClubRoleDto
import com.hakankuru.utep_android.features.clubs.data.ManagedClubDto
import com.hakankuru.utep_android.ui.components.ActionRow
import com.hakankuru.utep_android.ui.components.AppCard
import com.hakankuru.utep_android.ui.components.BannerTone
import com.hakankuru.utep_android.ui.components.ChipTone
import com.hakankuru.utep_android.ui.components.EmptyState
import com.hakankuru.utep_android.ui.components.LoadingBlock
import com.hakankuru.utep_android.ui.components.MessageBanner
import com.hakankuru.utep_android.ui.components.StatusChip
import com.hakankuru.utep_android.ui.components.UtepScreen
import com.hakankuru.utep_android.ui.theme.Spacing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton

@Composable
fun ManagedClubsScreen(
    viewModel: ManagedClubsViewModel,
    onBack: () -> Unit,
    onClubClick: (clubId: String, role: ClubRoleDto) -> Unit,
    onEventsClick: (clubId: String) -> Unit,
    onEditClick: (clubId: String) -> Unit,
    onPresidencyClick: (clubId: String) -> Unit,
) {
    val state by viewModel.state.collectAsState()

    UtepScreen(
        title = "Kulüp paneli",
        subtitle = "Yönettiğiniz kulüpler",
        onBack = onBack,
        actions = {
            IconButton(onClick = viewModel::refresh, enabled = !state.isLoading) {
                Icon(Icons.Filled.Refresh, contentDescription = "Yenile")
            }
        },
    ) {
        state.errorMessage?.let { MessageBanner(it, BannerTone.ERROR) }

        if (state.isLoading && state.clubs.isEmpty()) LoadingBlock()
        if (!state.isLoading && state.clubs.isEmpty() && state.errorMessage == null) {
            EmptyState(title = "Yönettiğiniz bir kulüp yok")
        }

        state.clubs.forEach { club ->
            ManagedClubCard(
                club = club,
                onMembersClick = { onClubClick(club.id, club.role) },
                onEventsClick = { onEventsClick(club.id) },
                onEditClick = { onEditClick(club.id) },
                onPresidencyClick = { onPresidencyClick(club.id) },
            )
        }
    }
}

@Composable
private fun ManagedClubCard(
    club: ManagedClubDto,
    onMembersClick: () -> Unit,
    onEventsClick: () -> Unit,
    onEditClick: () -> Unit,
    onPresidencyClick: () -> Unit,
) {
    AppCard {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Text(
                club.name,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            StatusChip(club.role.label(), club.role.tone())
        }
        ActionRow(title = "Üyeleri yönet", subtitle = "Üye ekle, yardımcı ya da yönetici ata", onClick = onMembersClick)
        ActionRow(title = "Etkinlikler", subtitle = "Etkinlik oluştur ve başvuruları yönet", onClick = onEventsClick)
        if (canEditClubInfo(club.role)) {
            ActionRow(title = "Kulüp bilgilerini düzenle", subtitle = null, onClick = onEditClick)
        }
        if (canRequestTransfer(club.role)) {
            ActionRow(title = "Başkanlık devri", subtitle = "Başkanlığı bir üyeye devret", onClick = onPresidencyClick)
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
