package com.scrumdapp.tribeservice.checkpoints.servicerequests

import com.scrumdapp.tribeservice.checkpoints.CheckpointPresence
import com.scrumdapp.tribeservice.checkpoints.SessionDateDto
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import tools.jackson.databind.PropertyNamingStrategies
import tools.jackson.databind.json.JsonMapper
import tools.jackson.module.kotlin.KotlinModule
import java.time.Instant
import java.time.LocalDate

class CheckpointServiceResponseDeserializationTest {

    private val objectMapper = JsonMapper.builder()
        .addModule(KotlinModule.Builder().build())
        .propertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE)
        .build()

    @Test
    fun `deserializes actual checkpoint service session response and serializes snake case`() {
        val json = """
            [
              {
                "id": 100,
                "startTime": "2026-11-24T11:00:00Z",
                "duration": 30,
                "groupId": 10,
                "ownerId": 1,
                "name": "Daily"
              }
            ]
        """.trimIndent()

        val sessions = objectMapper.readValue(json, Array<CheckpointSession>::class.java)

        assertEquals(1, sessions.size)
        val session = sessions.single()
        assertEquals(100L, session.id)
        assertEquals(Instant.parse("2026-11-24T11:00:00Z"), session.startTime)
        assertEquals(30L, session.duration)
        assertEquals(10L, session.groupId)
        assertEquals(1L, session.ownerId)
        assertEquals("Daily", session.name)

        val serialized = objectMapper.writeValueAsString(session)
        assertTrue(serialized.contains("\"start_time\""))
        assertTrue(serialized.contains("\"group_id\""))
        assertTrue(serialized.contains("\"owner_id\""))
        assertFalse(serialized.contains("\"startTime\""))
    }

    @Test
    fun `deserializes actual checkpoint service checkpoint response and serializes snake case`() {
        val json = """
            [
              {
                "id": 501,
                "sessionId": 100,
                "groupUser": 42,
                "presence": "ON_TIME",
                "stars": 4
              }
            ]
        """.trimIndent()

        val checkpoints = objectMapper.readValue(json, Array<Checkpoint>::class.java)

        assertEquals(1, checkpoints.size)
        val checkpoint = checkpoints.single()
        assertEquals(501L, checkpoint.id)
        assertEquals(100L, checkpoint.sessionId)
        assertEquals(42L, checkpoint.groupUser)
        assertEquals(CheckpointPresence.ON_TIME, checkpoint.presence)
        assertEquals(4, checkpoint.stars)

        val serialized = objectMapper.writeValueAsString(checkpoint)
        assertTrue(serialized.contains("\"session_id\""))
        assertTrue(serialized.contains("\"group_user\""))
        assertFalse(serialized.contains("\"sessionId\""))
        assertFalse(serialized.contains("\"groupUser\""))
    }

    @Test
    fun `deserializes actual checkpoint service dates response and serializes snake case`() {
        val json = """
            {
              "fromDate": "2026-12-02",
              "toDate": "2026-12-02",
              "dates": [
                {
                  "date": "2026-12-02",
                  "sessions": [100]
                }
              ]
            }
        """.trimIndent()

        val dates = objectMapper.readValue(json, SessionDateDto::class.java)

        assertEquals(LocalDate.parse("2026-12-02"), dates.fromDate)
        assertEquals(LocalDate.parse("2026-12-02"), dates.toDate)
        assertEquals(LocalDate.parse("2026-12-02"), dates.dates.single().date)
        assertEquals(listOf(100L), dates.dates.single().sessions)

        val serialized = objectMapper.writeValueAsString(dates)
        assertTrue(serialized.contains("\"from_date\""))
        assertTrue(serialized.contains("\"to_date\""))
        assertFalse(serialized.contains("\"fromDate\""))
        assertFalse(serialized.contains("\"toDate\""))
    }
}
