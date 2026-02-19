package info.adamdziedzic.pillstack.infrastructure.adapter.web

import info.adamdziedzic.pillstack.PillStackWebTestApplication
import info.adamdziedzic.pillstack.domain.model.*
import info.adamdziedzic.pillstack.domain.port.`in`.ListEventsUseCase
import org.mockito.kotlin.whenever
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.security.test.context.support.WithMockUser
import org.springframework.test.context.ContextConfiguration
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import java.time.Instant

@WebMvcTest(AuditLogController::class)
@ContextConfiguration(classes = [PillStackWebTestApplication::class])
class AuditLogControllerTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @MockitoBean
    private lateinit var listEventsUseCase: ListEventsUseCase

    private fun anEntry(
        userId: UserId = UserId.random(),
        eventType: EventType = EventType.TAKE,
        description: String = "Took morning medications",
        timestamp: Instant = Instant.parse("2026-01-15T08:00:00Z"),
        slotName: String? = "Morning"
    ) = AuditLogEntry(AuditLogEntryId.random(), userId, eventType, description, timestamp, slotName)

    @Test
    @WithMockUser
    fun `should return audit log entries for user`() {
        val userId = UserId.random()
        val entries = listOf(
            anEntry(userId = userId, eventType = EventType.TAKE, description = "Took morning medications", timestamp = Instant.parse("2026-01-15T08:00:00Z")),
            anEntry(userId = userId, eventType = EventType.PURCHASE, description = "Bought Aspirin x50", timestamp = Instant.parse("2026-01-14T12:00:00Z"), slotName = null)
        )
        whenever(listEventsUseCase.listEvents(userId)).thenReturn(entries)

        mockMvc.perform(get("/api/audit-log").header("X-User-Id", userId.value.toString()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(2))
            .andExpect(jsonPath("$[0].eventType").value("TAKE"))
            .andExpect(jsonPath("$[0].description").value("Took morning medications"))
            .andExpect(jsonPath("$[0].timestamp").value("2026-01-15T08:00:00Z"))
            .andExpect(jsonPath("$[0].slotName").value("Morning"))
            .andExpect(jsonPath("$[1].eventType").value("PURCHASE"))
            .andExpect(jsonPath("$[1].slotName").doesNotExist())
    }

    @Test
    @WithMockUser
    fun `should return empty list when no entries exist`() {
        val userId = UserId.random()
        whenever(listEventsUseCase.listEvents(userId)).thenReturn(emptyList())

        mockMvc.perform(get("/api/audit-log").header("X-User-Id", userId.value.toString()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(0))
    }
}
