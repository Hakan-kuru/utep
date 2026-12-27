package com.hakankuru.utep_android.features.applications.ui

import com.hakankuru.utep_android.features.events.data.ApplicationTypeDto
import com.hakankuru.utep_android.features.events.data.MyApplicationStatusDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ManagerDecisionRulesTest {

    @Test
    fun `pending application offers accept and reject, waitlist only when allowed`() {
        assertEquals(
            listOf(ManagerAction.ACCEPT, ManagerAction.REJECT),
            availableManagerActions(MyApplicationStatusDto.PENDING, waitlistAllowed = false),
        )
        assertTrue(
            availableManagerActions(MyApplicationStatusDto.PENDING, waitlistAllowed = true)
                .contains(ManagerAction.WAITLIST),
        )
    }

    @Test
    fun `accepted application can only be rejected and rejected one only accepted`() {
        assertEquals(listOf(ManagerAction.REJECT), availableManagerActions(MyApplicationStatusDto.ACCEPTED, true))
        assertEquals(listOf(ManagerAction.ACCEPT), availableManagerActions(MyApplicationStatusDto.REJECTED, true))
    }

    @Test
    fun `waitlisted and withdrawn applications offer no manager action`() {
        assertTrue(availableManagerActions(MyApplicationStatusDto.WAITLISTED, true).isEmpty())
        assertTrue(availableManagerActions(MyApplicationStatusDto.WITHDRAWN, true).isEmpty())
    }

    @Test
    fun `waitlist requires an approval-required event with a capacity`() {
        assertTrue(isWaitlistAllowed(ApplicationTypeDto.APPROVAL_REQUIRED, 30))
        assertFalse(isWaitlistAllowed(ApplicationTypeDto.APPROVAL_REQUIRED, null))
        assertFalse(isWaitlistAllowed(ApplicationTypeDto.PUBLIC, 30))
    }
}
