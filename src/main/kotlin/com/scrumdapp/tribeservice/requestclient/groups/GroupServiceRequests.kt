package com.scrumdapp.tribeservice.requestclient.groups

interface GroupServiceRequests {

    fun getGroups(): List<PartialGroupResponse>

    fun getGroup(groupId: Long): GroupResponse

    fun getGroupUsers(groupId: Long): List<GroupUserResponse>

    fun createGroup(dto: GroupCreateDto): GroupResponse
}