package com.hakankuru.utep_android.features.home.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class ProfileAccessTest {

    @Test
    fun `a plain student sees neither panel`() {
        assertEquals(ProfileAccess(showClubPanel = false, showAdminPanel = false), profileAccess(isAdmin = false, hasManagedClubs = false))
    }

    @Test
    fun `a club manager sees only the club panel`() {
        assertEquals(ProfileAccess(showClubPanel = true, showAdminPanel = false), profileAccess(isAdmin = false, hasManagedClubs = true))
    }

    @Test
    fun `an admin sees only the admin panel unless they also manage a club`() {
        assertEquals(ProfileAccess(showClubPanel = false, showAdminPanel = true), profileAccess(isAdmin = true, hasManagedClubs = false))
        assertEquals(ProfileAccess(showClubPanel = true, showAdminPanel = true), profileAccess(isAdmin = true, hasManagedClubs = true))
    }
}
