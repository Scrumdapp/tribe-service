package com.scrumdapp.tribeservice.requestclient.invites

interface InviteServiceRequests {

    fun validateSafetyToken(token: String): SafetyCodeResponse
}