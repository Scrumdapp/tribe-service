package com.scrumdapp.tribeservice.exceptions

import com.scrumdapp.pkgs.errorhandling.mvc.exceptions.ApplicationException
import org.slf4j.event.Level
import org.springframework.http.HttpStatus

class TribeNotFoundException(
    cause: Throwable? = null,
    level: Level = Level.DEBUG
): ApplicationException(
    HttpStatus.NOT_FOUND,
    "TRIBE_NOT_FOUND",
    "errors.tribe.notFound.title",
    "errors.tribe.notFound.description",
    level,
    cause
)