package info.adamdziedzic.pillstack.infrastructure.adapter.web

import info.adamdziedzic.pillstack.domain.model.Dosage
import info.adamdziedzic.pillstack.domain.model.Medication
import info.adamdziedzic.pillstack.domain.model.MedicationId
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

private const val TEST_USER_ID = "00000000-0000-0000-0000-000000000001"

@WebMvcTest(DoseActionController::class)
@ContextConfiguration(classes = [PillStackWebTestApplication::class])
class DoseActionControllerTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @MockitoBean
    private lateinit var takeDoseBatchUseCase: TakeDoseBatchUseCase

    @MockitoBean
    private lateinit var skipDoseBatchUseCase: SkipDoseBatchUseCase

    private val userId = UserId.fromString(TEST_USER_ID)

    private fun aMedication(name: String = "Aspirin", stock: Int = 100) = Medication(
        id = MedicationId.random(), userId = userId, name = name, stock = stock,
        dosageSchedule = mapOf("Morning" to Dosage(1))
    )

    private fun takeBatchRequest(slotName: String = "Morning") =
        """{"slotName":"$slotName"}"""

    @Test
    @WithMockUser(username = TEST_USER_ID)
    fun `should take dose batch successfully`() {
        whenever(takeDoseBatchUseCase.takeDoseBatch(any())).thenReturn(listOf(aMedication()))
        mockMvc.perform(post("/api/actions/take-batch").with(csrf())
            .contentType(MediaType.APPLICATION_JSON).content(takeBatchRequest())).andExpect(status().isOk())
    }

    @Test
    @WithMockUser(username = TEST_USER_ID)
    fun `should return 409 on insufficient stock`() {
        whenever(takeDoseBatchUseCase.takeDoseBatch(any())).thenThrow(IllegalArgumentException("Insufficient stock"))
        mockMvc.perform(post("/api/actions/take-batch").with(csrf())
            .contentType(MediaType.APPLICATION_JSON).content(takeBatchRequest())).andExpect(status().isConflict())
    }

    @Test
    @WithMockUser(username = TEST_USER_ID)
    fun `should skip dose batch successfully`() {
        whenever(skipDoseBatchUseCase.skipDoseBatch(any())).thenReturn(listOf(aMedication()))
        mockMvc.perform(post("/api/actions/skip-batch").with(csrf())
            .contentType(MediaType.APPLICATION_JSON).content(takeBatchRequest())).andExpect(status().isOk())
    }

    @Test
    @WithMockUser(username = TEST_USER_ID)
    fun `should return 200 with empty list when no medications for slot on skip`() {
        whenever(skipDoseBatchUseCase.skipDoseBatch(any())).thenReturn(emptyList())
        mockMvc.perform(post("/api/actions/skip-batch").with(csrf())
            .contentType(MediaType.APPLICATION_JSON).content(takeBatchRequest())).andExpect(status().isOk())
    }
}
