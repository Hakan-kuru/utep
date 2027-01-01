package com.hakankuru.utep_android.features.applications.ui

import com.hakankuru.utep_android.features.events.data.MyApplicationStatusDto
import org.junit.Assert.assertEquals
import org.junit.Test

class ApplicationGroupTest {

    @Test
    fun `each status maps to its manager tab`() {
        assertEquals(ApplicationGroup.PENDING, MyApplicationStatusDto.PENDING.group())
        assertEquals(ApplicationGroup.ACCEPTED, MyApplicationStatusDto.ACCEPTED.group())
        assertEquals(ApplicationGroup.WAITLISTED, MyApplicationStatusDto.WAITLISTED.group())
        assertEquals(ApplicationGroup.REJECTED, MyApplicationStatusDto.REJECTED.group())
    }

    @Test
    fun `withdrawn applications are listed under rejected`() {
        assertEquals(ApplicationGroup.REJECTED, MyApplicationStatusDto.WITHDRAWN.group())
    }
}
