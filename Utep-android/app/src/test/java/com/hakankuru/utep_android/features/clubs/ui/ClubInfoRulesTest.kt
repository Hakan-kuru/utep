package com.hakankuru.utep_android.features.clubs.ui

import com.hakankuru.utep_android.features.clubs.data.ClubRoleDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ClubInfoRulesTest {

    @Test
    fun `only president and vice president can edit club info`() {
        assertTrue(canEditClubInfo(ClubRoleDto.PRESIDENT))
        assertTrue(canEditClubInfo(ClubRoleDto.VICE_PRESIDENT))
        assertFalse(canEditClubInfo(ClubRoleDto.MANAGER))
    }

    @Test
    fun `name must be between 2 and 120 characters`() {
        assertEquals("Kulüp adı en az 2 karakter olmalı", validateClubInfo("A", ""))
        assertEquals("Kulüp adı en fazla 120 karakter olabilir", validateClubInfo("a".repeat(121), ""))
        assertNull(validateClubInfo("  Satranç  ", ""))
    }

    @Test
    fun `description may be at most 2000 characters`() {
        assertEquals("Açıklama en fazla 2000 karakter olabilir", validateClubInfo("Satranç", "a".repeat(2001)))
        assertNull(validateClubInfo("Satranç", "a".repeat(2000)))
    }
}
