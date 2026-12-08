package com.scrumdapp.tribeservice.requestclient.groups

data class GroupUserResponse (
    val userId: Long,
    val groupId: Long,
    val firstName: String,
    val lastName: String,
    val isGhost: Boolean
)