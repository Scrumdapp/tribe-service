package com.scrumdapp.tribeservice.requestclient.groups

import com.fasterxml.jackson.annotation.JsonProperty

data class PartialGroupResponse(
    val id: Long,
    val name: String,
    @JsonProperty("background_preference")
    val backgroundPreference: String?,

    val memberCount: Int
)