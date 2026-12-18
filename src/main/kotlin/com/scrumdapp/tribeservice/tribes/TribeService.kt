package com.scrumdapp.tribeservice.tribes

import com.scrumdapp.passportplugin.jwt.PassportContent
import com.scrumdapp.pkgs.kafka.KafkaService
import com.scrumdapp.pkgs.kafka.messages.groups.GroupUserAddedV1
import com.scrumdapp.tribeservice.exceptions.TribeNotFoundException
import com.scrumdapp.tribeservice.requestclient.groups.GroupCreateDto
import com.scrumdapp.tribeservice.requestclient.groups.GroupResponse
import com.scrumdapp.tribeservice.requestclient.groups.GroupServiceRequests
import com.scrumdapp.tribeservice.tribes.dto.TribeCreateDto
import com.scrumdapp.tribeservice.tribes.dto.TribeOverviewResponse
import com.scrumdapp.tribeservice.tribes.dto.TribePatchDto
import com.scrumdapp.tribeservice.tribes.dto.TribeResponseDto
import com.scrumdapp.tribeservice.tribes.dto.TribeGroupUser
import com.scrumdapp.tribeservice.tribes.dto.TribeGroupsResponseDto
import com.scrumdapp.tribeservice.tribes.models.Tribe
import com.scrumdapp.tribeservice.tribes.models.TribeCoach
import com.scrumdapp.tribeservice.tribes.models.TribeGroup
import org.springframework.stereotype.Service

@Service
class TribeService(
    private val kafkaService: KafkaService,
    private val tribeRepository: TribeRepository,
    private val groupServiceRequests: GroupServiceRequests,
    private val tribeGroupRepository: TribeGroupRepository,
    private val tribeCoachRepository: TribeCoachRepository
) {

    fun getTribes(userId: Long): List<TribeOverviewResponse> {
        val tribeGroups = tribeGroupRepository.findByUserId(userId)

        return tribeGroups
            .distinctBy { it.tribe }
            .map { it.tribe }
            .map { tribe -> tribe.toOverviewResponse(tribeGroups.count { it.tribe.id == tribe.id}) }
    }

    fun getTribeById(tribeId: Long): TribeResponseDto {
        val tribe = tribeRepository.getTribeById(tribeId) ?: throw TribeNotFoundException()
        val tribeGroups = tribeGroupRepository.findByTribeId(tribeId)

        return tribe.toResponse(tribeGroups)
    }

    fun getTribeGroups(tribeId: Long): List<TribeGroupsResponseDto> {
        val groupIds = tribeGroupRepository.findByTribeId(tribeId).mapTo(HashSet()) {it.groupId}
        val groupNames = groupServiceRequests.getGroups().filter { it.id in groupIds }.sortedBy { it.id }

        val tribeGroupUsers = mutableListOf<TribeGroupsResponseDto>()
        // if there are no more than a few 100 hundred groups in a tribe it will be fine
        for (id in groupIds) {
            val groupUsers = groupServiceRequests.getGroupUsers(id)
                .map { TribeGroupUser(it.userId, it.firstName, it.lastName) }

            tribeGroupUsers.add(TribeGroupsResponseDto(id, groupNames[id.toInt()].name, groupUsers))
        }
        return tribeGroupUsers
    }

    fun createTribe(dto: TribeCreateDto, userId: Long): TribeResponseDto {
        val tribe = Tribe().apply {
            this.ownerId = userId
            this.name = dto.name
        }
        val savedTribe = tribeRepository.save(tribe)

        val coach = TribeCoach(userId, tribe)

        tribeCoachRepository.save(coach)

        return savedTribe.toResponse(emptyList())
    }

    fun updateTribe(tribeId: Long, dto: TribePatchDto): TribeResponseDto {
        val tribe = tribeRepository.getTribeById(tribeId) ?: throw TribeNotFoundException()
        val tribeGroups = tribeGroupRepository.findByTribeId(tribeId)

        val patchedTribe = tribe.patch(dto)
        return patchedTribe.toResponse(tribeGroups)
    }

    fun createGroupInTribe(tribeId: Long, dto: GroupCreateDto): GroupResponse {
        val tribe = tribeRepository.getTribeById(tribeId) ?: throw TribeNotFoundException()

        val group = groupServiceRequests.createGroup(dto)
        tribeGroupRepository.save(TribeGroup(group.id, tribe))

        return group
    }

    fun addGroupsToTribe(tribeId: Long, groupIds: List<Long>) {
        if (groupIds.isEmpty()) return

        val passport = PassportContent.fromStaticSecurityContext()
        val tribe = tribeRepository.getTribeById(tribeId) ?: throw TribeNotFoundException()
        val tribeGroups = tribeGroupRepository.findByTribeId(tribeId)
        val coaches = tribeCoachRepository.findByTribeId(tribeId).map { it.userId }

        val newTribeGroups = mutableListOf<TribeGroup>()
        for (id in groupIds) {

            if (!passport.userGroups.contains(id)) continue
            if (tribeGroups.any { it.groupId == id}) continue

            val group = groupServiceRequests.getGroup(id)
            if (group.groupOwner != passport.userId) continue

            newTribeGroups.add(TribeGroup(id, tribe))
            sendAddCoachMessage(coaches.filter { it != passport.userId }, id)
        }
        tribeGroupRepository.saveAll(newTribeGroups)
    }

    fun deleteGroupFromTribe(tribeId: Long, groupId: Long) {
        val tribeGroup = tribeGroupRepository.findByGroupId(groupId) ?: throw TribeNotFoundException()
        if (tribeGroup.tribe.id != tribeId) throw TribeNotFoundException()
        tribeGroupRepository.removeByGroupId(groupId)
    }

    private fun sendAddCoachMessage(userIds: List<Long>, groupId: Long) {
        for (userId in userIds) {
            val payload = GroupUserAddedV1(userId, groupId, true, false)
            kafkaService.send(payload)
        }
    }

    fun getTribeGroupIds(tribeId: Long): List<Long> {
        val accessibleGroupIds = groupServiceRequests.getGroups().map { it.id }.toSet()
        return tribeGroupRepository.findByTribeId(tribeId)
            .map { it.groupId }
            .filter { it in accessibleGroupIds }
    }
}
