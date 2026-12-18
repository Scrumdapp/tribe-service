package com.scrumdapp.tribeservice.groups

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import tools.jackson.core.type.TypeReference
import tools.jackson.databind.ObjectMapper

class GroupServiceResponseDeserializationTest {

    private val objectMapper = ObjectMapper()

    @Test
    fun `deserializes actual group list and user response structures`() {
        val groupsJson = """
            [
              {
                "id": 2,
                "name": "Integration Group Two",
                "background_preference": "bg_green"
              }
            ]
        """.trimIndent()

        val groups = objectMapper.readValue(
            groupsJson,
            object : TypeReference<List<PartialGroup>>() {}
        )

        assertEquals(1, groups.size)
        assertEquals(2L, groups.single().id)
        assertEquals("Integration Group Two", groups.single().name)
        assertEquals("bg_green", groups.single().backgroundPreference)
        assertNull(groups.single().memberCount)

        val usersJson = """
            [
              {
                "user_id": 42,
                "group_id": 2,
                "first_name": "Local",
                "last_name": "Coach"
              }
            ]
        """.trimIndent()

        val users = objectMapper.readValue(
            usersJson,
            object : TypeReference<List<GroupUser>>() {}
        )

        assertEquals(
            GroupUser(42, 2, "Local", "Coach"),
            users.single()
        )
    }
}
