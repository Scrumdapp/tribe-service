package com.scrumdapp.tribeservice.invites

interface InviteServiceRequests {

    fun validateSafetyToken(token: String): SafetyCodeResponse
}