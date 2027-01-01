package com.hakankuru.utep_android.ui.navigation

import com.hakankuru.utep_android.features.clubs.data.ClubRoleDto

// Tüm rotalar tek yerde. Akışlar: Auth (giriş öncesi), Main (giriş sonrası ana alan),
// Club (kulüp yöneticisi), Admin (yönetim paneli). Gruplar NavGraph uzantılarıyla bağlanır.
internal object Routes {

    // --- Auth ---
    const val START = "start"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val FORGOT_PASSWORD = "password/forgot"

    // --- Main (alt sekmeli ana alan, detay ve profil ekranları) ---
    const val HOME = "home"
    const val EVENT_DETAIL = "events/{eventId}"
    fun eventDetail(eventId: String) = "events/$eventId"
    const val CLUB_APPLY = "club/apply"
    const val EMAIL_VERIFY = "account/email"
    const val MY_ATTENDANCE = "attendance/mine"

    // --- Club (yönetilen kulüpler) ---
    const val MANAGED_CLUBS = "clubs/managed"
    const val CLUB_EDIT = "club/{clubId}/edit"
    fun clubEdit(clubId: String) = "club/$clubId/edit"
    const val PRESIDENCY = "club/{clubId}/presidency"
    fun presidency(clubId: String) = "club/$clubId/presidency"
    const val MEMBERS = "club/{clubId}/members/{role}"
    fun members(clubId: String, role: ClubRoleDto) = "club/$clubId/members/${role.name}"
    const val CLUB_EVENTS = "club/{clubId}/events"
    fun clubEvents(clubId: String) = "club/$clubId/events"
    const val NEW_EVENT = "club/{clubId}/events/new"
    fun newEvent(clubId: String) = "club/$clubId/events/new"
    const val MANAGE_EVENT = "events/{eventId}/manage"
    fun manageEvent(eventId: String) = "events/$eventId/manage"
    const val EDIT_EVENT = "events/{eventId}/edit"
    fun editEvent(eventId: String) = "events/$eventId/edit"
    const val MANAGE_ATTENDANCE = "events/{eventId}/attendance"
    fun manageAttendance(eventId: String) = "events/$eventId/attendance"

    // --- Admin (yalnızca ADMIN) ---
    const val ADMIN_PANEL = "admin/panel"
    const val ADMIN_CLUBS = "admin/clubs"
    const val ADMIN_CREATE_CLUB = "admin/clubs/new"
    const val ADMIN_PRESIDENCY = "admin/presidency"

    // --- Dönüş bayrakları: bir ekran kaydedip geri dönünce üst ekran yenilenir ---
    const val EMAIL_VERIFIED = "email_verified"
    const val EVENTS_CHANGED = "events_changed"
    const val EVENT_EDITED = "event_edited"
    const val CLUB_EDITED = "club_edited"
}
