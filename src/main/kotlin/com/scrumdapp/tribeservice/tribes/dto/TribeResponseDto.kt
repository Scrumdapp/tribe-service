package com.scrumdapp.tribeservice.tribes.dto

data class TribeResponseDto(
    val id: Long,
    val name: String,
    val backgroundPreference: String?,
    val groupCount: Int,
    val groupsIds: List<Long>,
    val ownerId: Long,
    val isActive: Boolean,
)

