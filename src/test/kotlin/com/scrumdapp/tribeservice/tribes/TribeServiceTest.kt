package com.scrumdapp.tribeservice.tribes

import com.scrumdapp.tribeservice.groups.GroupServiceRequests
import com.scrumdapp.tribeservice.groups.GroupUser
import com.scrumdapp.tribeservice.groups.PartialGroup
import com.scrumdapp.tribeservice.tribes.models.TribeGroup
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when`

class TribeServiceTest {

    private val tribeRepository = mock(TribeRepository::class.java)
    private val groupServiceRequests = mock(GroupServiceRequests::class.java)
    private val tribeGroupRepository = mock(TribeGroupRepository::class.java)
    private val tribeCoachRepository = mock(TribeCoachRepository::class.java)

    private val service = TribeService(
        tribeRepository,
        groupServiceRequests,
        tribeGroupRepository,
        tribeCoachRepository
    )

    @Test
    fun `uses actual group user count when group response omits member count`() {
        val groupId = 2L
        val tribeGroup = TribeGroup().apply { this.groupId = groupId }

        `when`(tribeGroupRepository.findByTribeId(1L))
            .thenReturn(listOf(tribeGroup))
        `when`(groupServiceRequests.getGroups())
            .thenReturn(listOf(PartialGroup(groupId, "Group", "bg_green")))
        `when`(groupServiceRequests.getGroupUsers(groupId))
            .thenReturn(
                listOf(
                    GroupUser(42L, groupId, "Local", "Coach"),
                    GroupUser(1001L, groupId, "Alex", "Example")
                )
            )

        val result = service.getTribeGroups(1L)

        assertEquals(2, result.single().memberCount)
        verify(groupServiceRequests).getGroupUsers(groupId)
    }

    @Test
    fun `returns only tribe groups available to the current user`() {
        val availableGroupId = 2L
        val unavailableGroupId = 6L

        `when`(tribeGroupRepository.findByTribeId(1L))
            .thenReturn(
                listOf(
                    TribeGroup().apply { groupId = availableGroupId },
                    TribeGroup().apply { groupId = unavailableGroupId }
                )
            )
        `when`(groupServiceRequests.getGroups())
            .thenReturn(listOf(PartialGroup(availableGroupId, "Group", "bg_green")))

        assertEquals(
            listOf(availableGroupId),
            service.getTribeGroupIds(1L)
        )
    }
}
