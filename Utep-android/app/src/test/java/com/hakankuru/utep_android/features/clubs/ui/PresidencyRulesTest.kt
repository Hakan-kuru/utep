package com.hakankuru.utep_android.features.clubs.ui

import com.hakankuru.utep_android.features.clubs.data.ClubMemberDto
import com.hakankuru.utep_android.features.clubs.data.ClubRoleDto
import com.hakankuru.utep_android.features.clubs.data.MemberUserDto
import com.hakankuru.utep_android.features.clubs.data.PresidencyStatusDto
import com.hakankuru.utep_android.features.clubs.data.PresidencyTransferDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PresidencyRulesTest {

    private fun member(id: String, role: ClubRoleDto) = ClubMemberDto(
        id = "m-$id",
        role = role,
        joinedAt = "2026-01-01T00:00:00.000Z",
        user = MemberUserDto(id = id, firstName = "Ad$id", lastName = "Soyad"),
    )

    private fun transfer(status: PresidencyStatusDto, requestedBy: String = "vp") = PresidencyTransferDto(
        id = "t-1",
        clubId = "club-1",
        requestedById = requestedBy,
        candidateId = "manager",
        status = status,
        createdAt = "2026-12-01T00:00:00.000Z",
    )

    @Test
    fun `only president and vice president can request a transfer`() {
        assertTrue(canRequestTransfer(ClubRoleDto.PRESIDENT))
        assertTrue(canRequestTransfer(ClubRoleDto.VICE_PRESIDENT))
        assertFalse(canRequestTransfer(ClubRoleDto.MANAGER))
        assertFalse(canRequestTransfer(null))
    }

    @Test
    fun `candidates exclude me and the current president`() {
        val members = listOf(
            member("me", ClubRoleDto.VICE_PRESIDENT),
            member("president", ClubRoleDto.PRESIDENT),
            member("manager", ClubRoleDto.MANAGER),
        )
        assertEquals(listOf("manager"), transferCandidates(members, "me").map { it.user.id })
    }

    @Test
    fun `pending transfer can be cancelled by requester or president`() {
        assertTrue(canCancelTransfer(transfer(PresidencyStatusDto.PENDING), myUserId = "vp", myRole = ClubRoleDto.VICE_PRESIDENT))
        assertTrue(canCancelTransfer(transfer(PresidencyStatusDto.PENDING), myUserId = "president", myRole = ClubRoleDto.PRESIDENT))
    }

    @Test
    fun `other members cannot cancel and decided transfers cannot be cancelled`() {
        assertFalse(canCancelTransfer(transfer(PresidencyStatusDto.PENDING), myUserId = "manager", myRole = ClubRoleDto.MANAGER))
        assertFalse(canCancelTransfer(transfer(PresidencyStatusDto.APPROVED), myUserId = "vp", myRole = ClubRoleDto.VICE_PRESIDENT))
    }
}
