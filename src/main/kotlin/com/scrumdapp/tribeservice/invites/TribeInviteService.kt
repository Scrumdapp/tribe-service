package com.scrumdapp.tribeservice.invites

import com.scrumdapp.tribeservice.requestclient.invites.InviteServiceRequests
import com.scrumdapp.tribeservice.tribes.TribeCoachRepository
import com.scrumdapp.tribeservice.tribes.TribeGroupRepository
import com.scrumdapp.tribeservice.tribes.TribeRepository
import com.scrumdapp.tribeservice.tribes.models.TribeCoach
import org.springframework.stereotype.Service

@Service
class TribeInviteService(
    private val tribeRepository: TribeRepository,
    private val tribeCoachRepository: TribeCoachRepository,
    private val tribeGroupRepository: TribeGroupRepository,
    private val inviteServiceRequests: InviteServiceRequests,
) {

    fun addTribeCoach(userId: Long, tribeId: Long, safetyToken: String): TribeInviteResponseDto {

        if (!inviteServiceRequests.validateSafetyToken(safetyToken).valid) {
            throw RuntimeException("no valid token")
        }

        val tribe = tribeRepository.getTribeById(tribeId) ?: throw RuntimeException("Tribe doesn't exist")
        tribeCoachRepository.save(TribeCoach(userId, tribe))

        val groupIds = tribeGroupRepository.findByTribeId(tribeId).map { it.groupId }

        return TribeInviteResponseDto.fromEntity(tribe, groupIds)
    }
}