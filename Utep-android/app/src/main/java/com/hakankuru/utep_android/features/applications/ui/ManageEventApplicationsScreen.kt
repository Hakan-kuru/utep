package com.hakankuru.utep_android.features.applications.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.hakankuru.utep_android.features.applications.data.ManagerApplicationDto
import com.hakankuru.utep_android.features.events.data.EventDto
import com.hakankuru.utep_android.features.events.data.formatEventDate
import com.hakankuru.utep_android.features.events.ui.canCancelEvent
import com.hakankuru.utep_android.features.events.ui.canDeleteEvent
import com.hakankuru.utep_android.features.events.ui.canEditEvent
import com.hakankuru.utep_android.ui.components.AppCard
import com.hakankuru.utep_android.ui.components.BannerTone
import com.hakankuru.utep_android.ui.components.ChipTone
import com.hakankuru.utep_android.ui.components.EmptyState
import com.hakankuru.utep_android.ui.components.LoadingBlock
import com.hakankuru.utep_android.ui.components.MessageBanner
import com.hakankuru.utep_android.ui.components.StatusChip
import com.hakankuru.utep_android.ui.components.UtepScreen
import com.hakankuru.utep_android.ui.theme.Spacing
import java.time.Instant

@Composable
fun ManageEventApplicationsScreen(
    viewModel: ManageEventApplicationsViewModel,
    onBack: () -> Unit,
    onAttendanceClick: () -> Unit,
    onEditClick: () -> Unit,
) {
    val state by viewModel.state.collectAsState()
    val event = state.event
    val waitlistAllowed = event?.let { isWaitlistAllowed(it.applicationType, it.capacity) } ?: false
    var confirm by remember { mutableStateOf<EventAction?>(null) }
    var selectedTab by rememberSaveable { mutableStateOf(0) }
    val now = Instant.now()
    val canCancel = event != null && canCancelEvent(event, now)
    val canEdit = event != null && canEditEvent(event, now)
    val canDelete = event != null && canDeleteEvent(event, state.applications.isNotEmpty(), now)

    // Silme başarılı olunca etkinlik yok; ekran geri döner.
    LaunchedEffect(state.deleted) { if (state.deleted) onBack() }

    val groups = ApplicationGroup.entries
    val byGroup = state.applications.groupBy { it.status.group() }
    val visible = byGroup[groups[selectedTab]].orEmpty()

    UtepScreen(
        title = event?.name ?: "Başvurular",
        subtitle = "Başvuru yönetimi",
        onBack = onBack,
        scrollable = false,
        actions = {
            IconButton(onClick = viewModel::refresh, enabled = !state.isLoading && state.actingOn == null) {
                Icon(Icons.Filled.Refresh, contentDescription = "Yenile")
            }
        },
    ) {
        event?.let { EventSummary(it, accepted = byGroup[ApplicationGroup.ACCEPTED].orEmpty().size) }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            Button(onClick = onAttendanceClick, modifier = Modifier.weight(1f)) { Text("Yoklama") }
            if (canEdit) {
                OutlinedButton(onClick = onEditClick, enabled = state.actingOn == null, modifier = Modifier.weight(1f)) {
                    Text("Düzenle")
                }
            }
        }
        if (canCancel || canDelete) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                if (canCancel) {
                    OutlinedButton(onClick = { confirm = EventAction.CANCEL }, enabled = state.actingOn == null, modifier = Modifier.weight(1f)) {
                        Text("İptal et")
                    }
                }
                if (canDelete) {
                    OutlinedButton(onClick = { confirm = EventAction.DELETE }, enabled = state.actingOn == null, modifier = Modifier.weight(1f)) {
                        Text("Sil")
                    }
                }
            }
        }

        state.errorMessage?.let { MessageBanner(it, BannerTone.ERROR) }
        state.actionMessage?.let { MessageBanner(it, BannerTone.ERROR) }
        if (state.isLoading || state.actingOn != null) LoadingBlock()

        TabRow(selectedTabIndex = selectedTab, containerColor = MaterialTheme.colorScheme.background) {
            groups.forEachIndexed { index, group ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = {
                        Text(
                            "${group.label} (${byGroup[group].orEmpty().size})",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    },
                )
            }
        }

        if (!state.isLoading && visible.isEmpty() && state.errorMessage == null) {
            EmptyState(title = "Bu sekmede başvuru yok")
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
            items(visible, key = { it.id }) { application ->
                ApplicantCard(
                    application = application,
                    waitlistAllowed = waitlistAllowed,
                    busy = state.actingOn != null,
                    onAccept = { viewModel.accept(application.id) },
                    onReject = { viewModel.reject(application.id) },
                    onWaitlist = { viewModel.waitlist(application.id) },
                )
            }
        }
    }

    confirm?.let { action ->
        AlertDialog(
            onDismissRequest = { confirm = null },
            title = { Text(if (action == EventAction.CANCEL) "Etkinlik iptal edilsin mi?" else "Etkinlik silinsin mi?") },
            text = {
                Text(
                    if (action == EventAction.CANCEL) "Etkinlik iptal edilir. Mevcut başvuru kayıtları korunur."
                    else "Etkinlik kalıcı olarak silinir ve bu işlem geri alınamaz.",
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    confirm = null
                    if (action == EventAction.CANCEL) viewModel.cancelEvent() else viewModel.deleteEvent()
                }) { Text(if (action == EventAction.CANCEL) "İptal et" else "Sil") }
            },
            dismissButton = { TextButton(onClick = { confirm = null }) { Text("Vazgeç") } },
        )
    }
}

private enum class EventAction { CANCEL, DELETE }

// Etkinlik özeti: tarih, tür ve kabul edilen / kontenjan ilerlemesi.
@Composable
private fun EventSummary(event: EventDto, accepted: Int) {
    AppCard {
        Text(
            formatEventDate(event.startAt),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
        )
        val capacity = event.capacity
        if (capacity != null && capacity > 0) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Kontenjan $accepted / $capacity",
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.weight(1f),
                )
            }
            LinearProgressIndicator(
                progress = { (accepted.toFloat() / capacity).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                color = MaterialTheme.colorScheme.secondary,
            )
        } else {
            Text("Kabul edilen: $accepted", style = MaterialTheme.typography.titleSmall)
        }
    }
}

@Composable
private fun ApplicantCard(
    application: ManagerApplicationDto,
    waitlistAllowed: Boolean,
    busy: Boolean,
    onAccept: () -> Unit,
    onReject: () -> Unit,
    onWaitlist: () -> Unit,
) {
    val actions = availableManagerActions(application.status, waitlistAllowed)
    val group = application.status.group()
    val user = application.user
    val initials = listOfNotNull(user?.firstName?.firstOrNull(), user?.lastName?.firstOrNull())
        .joinToString("")
        .ifBlank { "?" }

    AppCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(initials, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            }
            Column(modifier = Modifier.weight(1f).padding(start = Spacing.md)) {
                Text(
                    user?.let { "${it.firstName} ${it.lastName}" } ?: "Öğrenci",
                    style = MaterialTheme.typography.titleSmall,
                )
                user?.studentNumber?.let {
                    Text("No $it", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            StatusChip(group.label, group.tone())
        }

        if (actions.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                actions.forEach { action ->
                    DecisionButton(
                        action = action,
                        enabled = !busy,
                        onClick = when (action) {
                            ManagerAction.ACCEPT -> onAccept
                            ManagerAction.REJECT -> onReject
                            ManagerAction.WAITLIST -> onWaitlist
                        },
                    )
                }
            }
        }
    }
}

// Karar düğmeleri: ✓ kabul, ✗ red, saat bekleme listesi. Metin yerine ikon; anlatım contentDescription'da.
@Composable
private fun DecisionButton(action: ManagerAction, enabled: Boolean, onClick: () -> Unit) {
    val (icon, description, container, content) = when (action) {
        ManagerAction.ACCEPT -> DecisionStyle(Icons.Filled.Check, "Kabul et", MaterialTheme.colorScheme.secondary, MaterialTheme.colorScheme.onSecondary)
        ManagerAction.REJECT -> DecisionStyle(Icons.Filled.Close, "Reddet", MaterialTheme.colorScheme.error, MaterialTheme.colorScheme.onError)
        ManagerAction.WAITLIST -> DecisionStyle(Icons.Filled.List, "Bekleme listesine al", MaterialTheme.colorScheme.tertiary, MaterialTheme.colorScheme.onTertiary)
    }
    FilledIconButton(
        onClick = onClick,
        enabled = enabled,
        colors = IconButtonDefaults.filledIconButtonColors(containerColor = container, contentColor = content),
        modifier = Modifier.padding(start = Spacing.sm),
    ) {
        Icon(icon, contentDescription = description)
    }
}

private data class DecisionStyle(
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val description: String,
    val container: androidx.compose.ui.graphics.Color,
    val content: androidx.compose.ui.graphics.Color,
)

private fun ApplicationGroup.tone(): ChipTone = when (this) {
    ApplicationGroup.PENDING -> ChipTone.WARNING
    ApplicationGroup.ACCEPTED -> ChipTone.SUCCESS
    ApplicationGroup.WAITLISTED -> ChipTone.PRIMARY
    ApplicationGroup.REJECTED -> ChipTone.ERROR
}

private fun ManagerAction.label(): String = when (this) {
    ManagerAction.ACCEPT -> "Kabul et"
    ManagerAction.REJECT -> "Reddet"
    ManagerAction.WAITLIST -> "Bekleme listesine al"
}
