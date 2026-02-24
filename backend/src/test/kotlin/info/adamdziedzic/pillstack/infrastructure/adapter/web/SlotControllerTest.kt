package info.adamdziedzic.pillstack.infrastructure.adapter.web

import info.adamdziedzic.pillstack.domain.model.TimeSlotConfiguration
import info.adamdziedzic.pillstack.domain.model.UserId
import info.adamdziedzic.pillstack.domain.port.`in`.GetSlotsUseCase
import info.adamdziedzic.pillstack.PillStackWebTestApplication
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
import java.time.LocalTime

private const val TEST_USER_ID = "00000000-0000-0000-0000-000000000001"

@WebMvcTest(SlotController::class)
@ContextConfiguration(classes = [PillStackWebTestApplication::class])
class SlotControllerTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @MockitoBean
    private lateinit var getSlotsUseCase: GetSlotsUseCase

    private val userId = UserId.fromString(TEST_USER_ID)

    @Test
    @WithMockUser(username = TEST_USER_ID)
    fun `should return slot configuration for user`() {
        val config = TimeSlotConfiguration(userId, LocalTime.of(8, 0), LocalTime.of(20, 0))
        whenever(getSlotsUseCase.getSlots(userId)).thenReturn(config)

        mockMvc.perform(get("/api/slots"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.Morning").value("08:00"))
            .andExpect(jsonPath("$.Evening").value("20:00"))
    }

    @Test
    @WithMockUser(username = TEST_USER_ID)
    fun `should return 404 when no slot configuration exists`() {
        whenever(getSlotsUseCase.getSlots(userId)).thenReturn(null)

        mockMvc.perform(get("/api/slots"))
            .andExpect(status().isNotFound())
    }
}
