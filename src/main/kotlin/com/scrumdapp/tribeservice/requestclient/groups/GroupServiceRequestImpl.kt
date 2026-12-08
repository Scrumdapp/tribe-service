package com.scrumdapp.tribeservice.requestclient.groups

import com.scrumdapp.tribeservice.requestclient.DownstreamRequestClient
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.HttpMethod
import org.springframework.stereotype.Service

@Service
class GroupServiceRequestImpl(
    @Value($$"${services.groupService}") private val groupServiceUrl: String,
    private val requestClient: DownstreamRequestClient
): GroupServiceRequests {
    override fun getGroups(): List<PartialGroupResponse> {
        return requestClient.performRequest(HttpMethod.GET, "$groupServiceUrl/groups")
    }

    override fun getGroup(groupId: Long): GroupResponse {
        return requestClient.performRequest(HttpMethod.GET, "$groupServiceUrl/groups/$groupId")
    }

    override fun getGroupUsers(groupId: Long): List<GroupUserResponse> {
        return requestClient.performRequest(HttpMethod.GET, "$groupServiceUrl/groups/$groupId/users")
    }

    override fun createGroup(dto: GroupCreateDto): GroupResponse {
        return requestClient.performRequest(HttpMethod.POST, "$groupServiceUrl/groups", )
    }
}

