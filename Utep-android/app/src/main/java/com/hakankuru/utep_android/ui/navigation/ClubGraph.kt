package com.hakankuru.utep_android.ui.navigation

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.hakankuru.utep_android.features.applications.ui.ManageEventApplicationsScreen
import com.hakankuru.utep_android.features.applications.ui.ManageEventApplicationsViewModel
import com.hakankuru.utep_android.features.attendance.ui.ManageEventAttendanceScreen
import com.hakankuru.utep_android.features.attendance.ui.ManageEventAttendanceViewModel
import com.hakankuru.utep_android.features.clubs.ui.ClubEditScreen
import com.hakankuru.utep_android.features.clubs.ui.ClubMembersScreen
import com.hakankuru.utep_android.features.clubs.ui.ManagedClubsScreen
import com.hakankuru.utep_android.features.clubs.ui.ManagedClubsViewModel
import com.hakankuru.utep_android.features.clubs.ui.PresidencyScreen
import com.hakankuru.utep_android.features.clubs.ui.PresidencyViewModel
import com.hakankuru.utep_android.features.events.ui.ClubEventsScreen
import com.hakankuru.utep_android.features.events.ui.ClubEventsViewModel
import com.hakankuru.utep_android.features.events.ui.EditEventScreen
import com.hakankuru.utep_android.features.events.ui.NewEventScreen

// Kulüp yöneticisi akışı: yönetilen kulüpler → kulüp → etkinlik → başvuru / yoklama / düzenleme.
// Dönüşte yenileme, bir önceki ekrandaki bayrakla yapılır.
internal fun NavGraphBuilder.clubGraph(navController: NavHostController) {
    composable(Routes.MANAGED_CLUBS) { entry ->
        val viewModel: ManagedClubsViewModel = hiltViewModel(entry)
        val edited by entry.savedStateHandle.getStateFlow(Routes.CLUB_EDITED, false).collectAsState()
        LaunchedEffect(edited) {
            if (edited) {
                viewModel.refresh()
                entry.savedStateHandle[Routes.CLUB_EDITED] = false
            }
        }
        ManagedClubsScreen(
            viewModel = viewModel,
            onBack = { navController.popBackStack() },
            onClubClick = { clubId, role -> navController.navigate(Routes.members(clubId, role)) },
            onEventsClick = { clubId -> navController.navigate(Routes.clubEvents(clubId)) },
            onEditClick = { clubId -> navController.navigate(Routes.clubEdit(clubId)) },
            onPresidencyClick = { clubId -> navController.navigate(Routes.presidency(clubId)) },
        )
    }

    composable(Routes.CLUB_EDIT) {
        ClubEditScreen(
            onBack = { navController.popBackStack() },
            onSaved = {
                navController.previousBackStackEntry?.savedStateHandle?.set(Routes.CLUB_EDITED, true)
                navController.popBackStack()
            },
        )
    }

    composable(Routes.PRESIDENCY) {
        PresidencyScreen(
            viewModel = hiltViewModel<PresidencyViewModel>(),
            onBack = { navController.popBackStack() },
        )
    }

    composable(Routes.MEMBERS) {
        ClubMembersScreen(
            viewModel = hiltViewModel(),
            onBack = { navController.popBackStack() },
        )
    }

    composable(Routes.CLUB_EVENTS) { entry ->
        val clubId = entry.arguments?.getString("clubId").orEmpty()
        val handle = entry.savedStateHandle
        val changed by handle.getStateFlow(Routes.EVENTS_CHANGED, false).collectAsState()
        val viewModel: ClubEventsViewModel = hiltViewModel(entry)
        // Yeni etkinlik yayınlanıp geri dönülünce liste yeniden yüklenir.
        LaunchedEffect(changed) {
            if (changed) {
                viewModel.refresh()
                handle[Routes.EVENTS_CHANGED] = false
            }
        }
        ClubEventsScreen(
            viewModel = viewModel,
            onBack = { navController.popBackStack() },
            onNewEventClick = { navController.navigate(Routes.newEvent(clubId)) },
            onManageEventClick = { id -> navController.navigate(Routes.manageEvent(id)) },
        )
    }

    composable(Routes.NEW_EVENT) { entry ->
        NewEventScreen(
            viewModel = hiltViewModel(entry),
            onBack = { navController.popBackStack() },
            onPublished = {
                navController.previousBackStackEntry?.savedStateHandle?.set(Routes.EVENTS_CHANGED, true)
                navController.popBackStack()
            },
        )
    }

    composable(Routes.MANAGE_EVENT) { entry ->
        val eventId = entry.arguments?.getString("eventId").orEmpty()
        val viewModel: ManageEventApplicationsViewModel = hiltViewModel(entry)
        val edited by entry.savedStateHandle.getStateFlow(Routes.EVENT_EDITED, false).collectAsState()
        LaunchedEffect(edited) {
            if (edited) {
                viewModel.refresh()
                entry.savedStateHandle[Routes.EVENT_EDITED] = false
            }
        }
        ManageEventApplicationsScreen(
            viewModel = viewModel,
            onBack = { navController.popBackStack() },
            onAttendanceClick = { navController.navigate(Routes.manageAttendance(eventId)) },
            onEditClick = { navController.navigate(Routes.editEvent(eventId)) },
        )
    }

    composable(Routes.EDIT_EVENT) {
        EditEventScreen(
            onBack = { navController.popBackStack() },
            onSaved = {
                navController.previousBackStackEntry?.savedStateHandle?.set(Routes.EVENT_EDITED, true)
                navController.popBackStack()
            },
        )
    }

    composable(Routes.MANAGE_ATTENDANCE) {
        ManageEventAttendanceScreen(
            viewModel = hiltViewModel<ManageEventAttendanceViewModel>(),
            onBack = { navController.popBackStack() },
        )
    }
}
