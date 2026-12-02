package com.scrumdapp.tribeservice.checkpoints.servicerequests

import com.fasterxml.jackson.annotation.JsonAlias
import java.time.Instant

data class CheckpointSession(
    val id: Long,
    @JsonAlias("startTime")
    val startTime: Instant,
    val duration: Long,
    @JsonAlias("groupId")
    val groupId: Long,
    @JsonAlias("ownerId")
    val ownerId: Long,
    val name: String?,
)
