package com.hakankuru.utep_android.features.events.data

import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

// Backend ISO-8601 (UTC) gönderir; ekranda cihazın saat dilimiyle gösterilir.
private val DISPLAY: DateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")

fun formatEventDate(iso: String, zone: ZoneId = ZoneId.systemDefault()): String =
    runCatching { DISPLAY.format(Instant.parse(iso).atZone(zone)) }.getOrDefault(iso)

// Yönetici formunda girilen yerel tarih ("dd.MM.yyyy HH:mm") UTC anına çevrilir; geçersizse null.
fun parseEventDate(input: String, zone: ZoneId = ZoneId.systemDefault()): Instant? =
    runCatching { LocalDateTime.parse(input.trim(), DISPLAY).atZone(zone).toInstant() }.getOrNull()

// Backend'in gönderdiği ISO-8601 değeri; okunamazsa null.
fun parseIsoInstant(iso: String): Instant? = runCatching { Instant.parse(iso) }.getOrNull()
