package com.scrumdapp.tribeservice.invites

import com.scrumdapp.tribeservice.tribes.models.Tribe

data class TribeInviteResponse(
    val id: Long,
    val name: String,
    val backgroundPreference: String?,
    val groupCount: Int,
    val groupIds: List<Long>,
    val isActive: Boolean,
) {
    companion object {
        fun fromEntity(tribe: Tribe, groupIds: List<Long>): TribeInviteResponse {
            return TribeInviteResponse(
                tribe.id,
                tribe.name,
                tribe.backgroundPreference,
                groupIds.count(),
                groupIds,
                tribe.isActive
            )
        }
    }
}