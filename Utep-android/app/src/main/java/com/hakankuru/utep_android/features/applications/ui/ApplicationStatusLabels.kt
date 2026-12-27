package com.hakankuru.utep_android.features.applications.ui

import com.hakankuru.utep_android.features.events.data.MyApplicationStatusDto

internal fun MyApplicationStatusDto.label(): String = when (this) {
    MyApplicationStatusDto.PENDING -> "beklemede"
    MyApplicationStatusDto.ACCEPTED -> "kabul edildi"
    MyApplicationStatusDto.REJECTED -> "reddedildi"
    MyApplicationStatusDto.WAITLISTED -> "bekleme listesinde"
    MyApplicationStatusDto.WITHDRAWN -> "geri çekildi"
}
