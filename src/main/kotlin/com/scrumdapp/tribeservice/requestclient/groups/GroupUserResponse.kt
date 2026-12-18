package com.scrumdapp.tribeservice.requestclient.groups

import com.fasterxml.jackson.annotation.JsonProperty

data class GroupUser (
    @JsonProperty("user_id")
    val userId: Long,
    @JsonProperty("group_id")
    val groupId: Long,
    @JsonProperty("first_name")
    val firstName: String,
    @JsonProperty("last_name")
    val lastName: String,
    @JsonProperty("is_ghost")
    val isGhost: Boolean? = null
)