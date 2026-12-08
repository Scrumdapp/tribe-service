package com.scrumdapp.tribeservice.requestclient.invites

import com.scrumdapp.tribeservice.requestclient.DownstreamRequestClient
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.HttpMethod
import org.springframework.stereotype.Service

@Service
class InviteServiceRequestImpl(
    @Value($$"${services.invite-service}") private val inviteServiceUrl: String,
    private val requestClient: DownstreamRequestClient
): InviteServiceRequests {

    override fun validateSafetyToken(token: String): SafetyCodeResponse {
        return requestClient.performRequest(HttpMethod.GET, "$inviteServiceUrl/invites/safety?token=$token")
    }
}