package com.scrumdapp.tribeservice.checkpoints

import com.scrumdapp.tribeservice.checkpoints.dto.*
import com.scrumdapp.tribeservice.checkpoints.servicerequests.CheckpointServiceRequests
import com.scrumdapp.tribeservice.groups.GroupServiceRequests
import com.scrumdapp.tribeservice.tribes.TribeService
import org.springframework.stereotype.Service
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.YearMonth
import java.time.temporal.ChronoUnit

@Service
class TribeCheckpointService(
    private val tribeService: TribeService,
    private val checkpointServiceRequests: CheckpointServiceRequests,
    private val groupServiceRequests: GroupServiceRequests
) {

    fun getCheckpoints(
        tribeId: Long,
        date: LocalDate
    ): List<TribeCheckpointsDto> {

        val groups = tribeService.getTribeGroupIds(tribeId)

        val sessionsByGroup = groups.associate { group ->
            group to checkpointServiceRequests
                .getCheckpointSessions(group, date)
        }

        val sessionNames = sessionsByGroup.values
            .flatten()
            .mapNotNull { it.name }
            .distinct()

        val usersByGroup = mutableMapOf<Long, List<com.scrumdapp.tribeservice.groups.GroupUser>>()

        return sessionNames.map { sessionName ->

            val groupSessions = groups.map { groupId ->

                val session = sessionsByGroup[groupId]
                    ?.find { it.name == sessionName }

                if (session == null) {
                    TribeCheckpointGroup(
                        groupId = groupId,
                        status = SessionStatus.NOT_STARTED,
                        session = null
                    )
                } else {

                    val checkpoints = checkpointServiceRequests
                        .getCheckpointsBySessionId(
                            groupId,
                            session.id
                        )

                    val users = usersByGroup.getOrPut(groupId) {
                        groupServiceRequests.getGroupUsers(groupId)
                    }

                    val presences = checkpoints.mapNotNull { checkpoint ->
                        val presence = checkpoint.presence
                            ?: return@mapNotNull null

                        val user = users.find {
                            it.userId == checkpoint.groupUser
                        } ?: return@mapNotNull null

                        TribeCheckpointPresence(
                            presence = presence,
                            name = "${user.firstName} ${user.lastName}"
                        )
                    }

                    val stars = checkpoints.mapNotNull { it.stars }

                    val averageStars = if (stars.isEmpty()) {
                        0.0
                    } else {
                        stars.average()
                    }

                    val endTime = session.startTime
                        .plus(session.duration, ChronoUnit.MINUTES)

                    val status = if (
                        Instant.now().isBefore(endTime)
                    ) {
                        SessionStatus.OPEN
                    } else {
                        SessionStatus.CLOSED
                    }

                    TribeCheckpointGroup(
                        groupId = groupId,
                        status = status,
                        session = TribeCheckpointSession(
                            sessionId = session.id,
                            startedTime = session.startTime
                                .atZone(ZoneId.systemDefault())
                                .toLocalTime(),
                            presences = presences,
                            averageStats = averageStars
                        )
                    )
                }
            }

            TribeCheckpointsDto(
                sessionName = sessionName,
                groupSessions = groupSessions
            )
        }
    }
    fun getCheckpointDates(
        tribeId: Long,
        month: YearMonth?
    ): SessionDateDto {

        val groups = tribeService.getTribeGroupIds(tribeId)

        val responses = groups.map { group ->
            checkpointServiceRequests.getCheckpointDates(
                group,
                month
            )
        }

        val dates = responses
            .flatMap { it.dates }
            .groupBy { it.date }
            .map { (date, sessions) ->
                SessionDates(
                    date = date,
                    sessions = sessions
                        .flatMap { it.sessions }
                        .distinct()
                )
            }
            .sortedByDescending { it.date }

        return SessionDateDto(
            fromDate = responses.mapNotNull { it.fromDate }.minOrNull(),
            toDate = responses.mapNotNull { it.toDate }.maxOrNull(),
            dates = dates
        )
    }

    fun getCheckpointMonths(
        tribeId: Long
    ): List<String> {

        return tribeService.getTribeGroupIds(tribeId)
            .flatMap { groupId ->
                checkpointServiceRequests.getCheckpointMonths(groupId)
            }
            .distinct()
            .sortedDescending()
    }
}