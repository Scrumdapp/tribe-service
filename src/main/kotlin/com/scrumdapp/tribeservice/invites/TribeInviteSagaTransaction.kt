package com.scrumdapp.tribeservice.invites

import com.scrumdapp.pkgs.kafka.saga.SagaEvent
import com.scrumdapp.pkgs.kafka.saga.messages.tribes.AddUserToTribeSagaEventV1
import com.scrumdapp.pkgs.kafka.saga.transaction.SagaTransaction
import org.springframework.stereotype.Component

@Component
class TribeInviteSageTransaction(
    private val tribeInviteService: TribeInviteService
): SagaTransaction<AddUserToTribeSagaEventV1>(AddUserToTribeSagaEventV1::class.java) {

    override fun execute(event: SagaEvent<AddUserToTribeSagaEventV1>) {
        logger.info("Invoking addUserToTribeEventV1 ${event.sagaId}")
        tribeInviteService.addTribeCoach(event.body.userId, event.body.tribeId)
    }

    override fun compensate(event: SagaEvent<AddUserToTribeSagaEventV1>) {
        tribeInviteService.removeTribeCoach(event.body.userId, event.body.tribeId)
    }
}