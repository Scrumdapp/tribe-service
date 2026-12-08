package com.scrumdapp.tribeservice.requestclient.groups

import com.scrumdapp.passportplugin.jwt.PassportContent
import org.springframework.context.annotation.Primary
import org.springframework.context.annotation.Profile
import org.springframework.stereotype.Service

@Service
@Primary
@Profile("use-mock-service")
class GroupServiceRequestMock(): GroupServiceRequests {
    override fun getGroups(): List<PartialGroupResponse> {
        return listOf(
            PartialGroupResponse(1, "Inner space", null, 4),
            PartialGroupResponse(2, "Middle space", "4_5", 6),
            PartialGroupResponse(6, "Outer space", "bg_green", 2),
        )
    }

    override fun getGroup(groupId: Long): GroupResponse {
        return GroupResponse(
            groupId,
            "Inner space",
            null,
            true,
            emptyList(),
            1
        )
    }

    override fun getGroupUsers(groupId: Long): List<GroupUserResponse> {
        return listOf(
            GroupUserResponse(1, groupId, "Johny", "Dab", false),
            GroupUserResponse(2, groupId, "KVM", "", false),
            GroupUserResponse(4, groupId, "Meh", "Mc Meh", false),
            GroupUserResponse(6, groupId, "Max", "", false),
            GroupUserResponse(22, groupId, "John", "Doe", false),
        )
    }

    override fun createGroup(dto: GroupCreateDto): GroupResponse {
        val userId = PassportContent.fromStaticSecurityContext().userId

        return GroupResponse(
            6,
            dto.name,
            null,
            true,
            emptyList(),
            userId
        )
    }
}