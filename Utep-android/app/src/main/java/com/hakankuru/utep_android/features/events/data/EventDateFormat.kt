package com.hakankuru.utep_android.features.events.data

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

// Backend ISO-8601 (UTC) gönderir; ekranda cihazın saat dilimiyle gösterilir.
private val DISPLAY: DateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")

fun formatEventDate(iso: String, zone: ZoneId = ZoneId.systemDefault()): String =
    runCatching { DISPLAY.format(Instant.parse(iso).atZone(zone)) }.getOrDefault(iso)
