package com.scrumdapp.tribeservice.invites

import com.scrumdapp.passportplugin.annotations.passportController.Passport
import com.scrumdapp.passportplugin.jwt.PassportContent
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/tribes/{tribeId}/coaches")
class TribeInviteController(
    val tribeInviteService: TribeInviteService
) {

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun addTribeCoach(
        @PathVariable("tribeId") tribeId: Long,
        @RequestParam(required = true) token: String,
        @Passport passport: PassportContent
    ): TribeInviteResponseDto {
        return tribeInviteService.addTribeCoach(passport.userId, tribeId, token)
    }
}