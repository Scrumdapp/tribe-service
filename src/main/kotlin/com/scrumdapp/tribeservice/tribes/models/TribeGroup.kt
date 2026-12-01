package com.scrumdapp.tribeservice.tribes.models

import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table

@Entity
@Table(name = "tribe_groups")
class TribeGroup {

    constructor(groupId: Long, tribe: Tribe) {
        this.groupId = groupId
        this.tribe = tribe
    }

    @Id
    var groupId: Long = 0

    @ManyToOne
    @JoinColumn(name = "tribe_id", nullable = false)
    var tribe: Tribe = Tribe()
}