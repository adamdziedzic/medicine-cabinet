package info.adamdziedzic.pillstack.infrastructure.adapter.web

import info.adamdziedzic.pillstack.domain.model.Dosage
import info.adamdziedzic.pillstack.domain.model.Medication
import info.adamdziedzic.pillstack.domain.model.MedicationId
import info.adamdziedzic.pillstack.domain.model.TimeSlot
import info.adamdziedzic.pillstack.domain.model.UserId
import info.adamdziedzic.pillstack.domain.port.`in`.TakeDoseBatchUseCase
import info.adamdziedzic.pillstack.domain.port.`in`.SkipDoseBatchUseCase
import info.adamdziedzic.pillstack.PillStackWebTestApplication
import org.mockito.kotlin.any
import org.mockito.kotlin.whenever
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.http.MediaType
import org.springframework.security.test.context.support.WithMockUser
import org.springframework.test.context.ContextConfiguration
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf

@WebMvcTest(DoseActionController::class)
@ContextConfiguration(classes = [PillStackWebTestApplication::class])
class DoseActionControllerTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @MockitoBean
    private lateinit var takeDoseBatchUseCase: TakeDoseBatchUseCase

    @MockitoBean
    private lateinit var skipDoseBatchUseCase: SkipDoseBatchUseCase

    private fun aMedication(userId: UserId, name: String = "Aspirin", stock: Int = 100) = Medication(
        id = MedicationId.random(), userId = userId, name = name, stock = stock,
        dosageSchedule = mapOf(TimeSlot("Morning", 8) to Dosage(1))
    )

    private fun takeBatchRequest(slotName: String = "Morning", hour: Int = 8) =
        """{"slotName":"$slotName","hour":$hour}"""

    @Test
    @WithMockUser(value = "some.user")
    fun `should take dose batch successfully`() {
        val userId = UserId.random(); whenever(takeDoseBatchUseCase.takeDoseBatch(any())).thenReturn(listOf(aMedication(userId)))
        mockMvc.perform(post("/api/actions/take-batch").with(csrf()).header("X-User-Id", userId.value.toString())
            .contentType(MediaType.APPLICATION_JSON).content(takeBatchRequest())).andExpect(status().isOk())
    }

    @Test
    @WithMockUser(value = "some.user")
    fun `should return 409 on insufficient stock`() {
        val userId = UserId.random(); whenever(takeDoseBatchUseCase.takeDoseBatch(any())).thenThrow(IllegalArgumentException("Insufficient stock"))
        mockMvc.perform(post("/api/actions/take-batch").with(csrf()).header("X-User-Id", userId.value.toString())
            .contentType(MediaType.APPLICATION_JSON).content(takeBatchRequest())).andExpect(status().isConflict())
    }

    @Test
    @WithMockUser(value = "some.user")
    fun `should skip dose batch successfully`() {
        val userId = UserId.random(); whenever(skipDoseBatchUseCase.skipDoseBatch(any())).thenReturn(listOf(aMedication(userId)))
        mockMvc.perform(post("/api/actions/skip-batch").with(csrf()).header("X-User-Id", userId.value.toString())
            .contentType(MediaType.APPLICATION_JSON).content(takeBatchRequest())).andExpect(status().isOk())
    }

    @Test
    @WithMockUser(value = "some.user")
    fun `should return 200 with empty list when no medications for slot on skip`() {
        val userId = UserId.random(); whenever(skipDoseBatchUseCase.skipDoseBatch(any())).thenReturn(emptyList())
        mockMvc.perform(post("/api/actions/skip-batch").with(csrf()).header("X-User-Id", userId.value.toString())
            .contentType(MediaType.APPLICATION_JSON).content(takeBatchRequest())).andExpect(status().isOk())
    }
}
