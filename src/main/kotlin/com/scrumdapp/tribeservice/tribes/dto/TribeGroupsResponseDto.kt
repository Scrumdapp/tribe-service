package com.scrumdapp.tribeservice.tribes.dto

data class TribeGroupsResponseDto(
    val id: Long,
    val name: String,
    val users: List<TribeGroupUser>
)