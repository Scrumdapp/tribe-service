package com.scrumdapp.tribeservice.checkpoints.servicerequests

import com.fasterxml.jackson.annotation.JsonAlias
import com.scrumdapp.tribeservice.checkpoints.CheckpointPresence

data class Checkpoint(
    val id: Long,
    @JsonAlias("sessionId")
    val sessionId: Long,
    @JsonAlias("groupUser")
    val groupUser: Long,
    val presence: CheckpointPresence?,
    val impediment: String?,
    val stars: Int?,
    val comment: String?,
)