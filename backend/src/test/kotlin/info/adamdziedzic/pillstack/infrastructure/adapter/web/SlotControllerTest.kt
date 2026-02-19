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

@WebMvcTest(SlotController::class)
@ContextConfiguration(classes = [PillStackWebTestApplication::class])
class SlotControllerTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @MockitoBean
    private lateinit var getSlotsUseCase: GetSlotsUseCase

    @Test
    @WithMockUser(value = "some.user")
    fun `should return slot configuration for user`() {
        val userId = UserId.random()
        val config = TimeSlotConfiguration(userId, LocalTime.of(8, 0), LocalTime.of(20, 0))
        whenever(getSlotsUseCase.getSlots(userId)).thenReturn(config)

        mockMvc.perform(get("/api/slots").header("X-User-Id", userId.value.toString()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.Morning").value("08:00"))
            .andExpect(jsonPath("$.Evening").value("20:00"))
    }

    @Test
    @WithMockUser(value = "some.user")
    fun `should return 404 when no slot configuration exists`() {
        val userId = UserId.random()
        whenever(getSlotsUseCase.getSlots(userId)).thenReturn(null)

        mockMvc.perform(get("/api/slots").header("X-User-Id", userId.value.toString()))
            .andExpect(status().isNotFound())
    }
}
