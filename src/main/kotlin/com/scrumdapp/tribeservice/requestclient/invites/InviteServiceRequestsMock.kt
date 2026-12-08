package com.scrumdapp.tribeservice.requestclient.invites

import org.springframework.context.annotation.Primary
import org.springframework.context.annotation.Profile
import org.springframework.stereotype.Service

@Service
@Primary
@Profile("use-mock-service")
class InviteServiceRequestsMock(): InviteServiceRequests {
    override fun validateSafetyToken(token: String): SafetyCodeResponse {
        return SafetyCodeResponse(true)
    }
}