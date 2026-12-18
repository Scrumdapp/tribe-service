package com.scrumdapp.tribeservice.checkpoints

import com.fasterxml.jackson.annotation.JsonAlias
import java.time.LocalDate

data class SessionDateDto(
    @JsonAlias("fromDate")
    val fromDate: LocalDate?,
    @JsonAlias("toDate")
    val toDate: LocalDate?,
    val dates: List<SessionDates>,
)

data class SessionDates(
    val date: LocalDate,
    val sessions: List<Long>
)