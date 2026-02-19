package info.adamdziedzic.pillstack.infrastructure.adapter.web

import info.adamdziedzic.pillstack.domain.model.Dosage
import info.adamdziedzic.pillstack.domain.model.Medication
import info.adamdziedzic.pillstack.domain.model.MedicationId
import info.adamdziedzic.pillstack.domain.model.TimeSlot
import info.adamdziedzic.pillstack.domain.model.UserId
import info.adamdziedzic.pillstack.domain.port.`in`.CreateMedicationUseCase
import info.adamdziedzic.pillstack.domain.port.`in`.ListMedicationsUseCase
import info.adamdziedzic.pillstack.PillStackWebTestApplication
import org.mockito.kotlin.any
import org.mockito.kotlin.argThat
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.test.context.ContextConfiguration
import org.springframework.http.MediaType
import org.springframework.security.test.context.support.WithMockUser
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.content
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf

@WebMvcTest(MedicationController::class)
@ContextConfiguration(classes = [PillStackWebTestApplication::class])
class MedicationControllerTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @MockitoBean
    private lateinit var listMedicationsUseCase: ListMedicationsUseCase

    @MockitoBean
    private lateinit var createMedicationUseCase: CreateMedicationUseCase

    private fun aMedication(userId: UserId, name: String, stock: Int) = Medication(
        id = MedicationId.random(),
        userId = userId,
        name = name,
        stock = stock,
        dosageSchedule = mapOf(TimeSlot("Morning", 8) to Dosage(1))
    )

    private fun createMedicationRequest(name: String, stock: Int) =
        """{"name":"$name","stock":$stock}"""

    private fun createMedicationRequestWithSchedule(name: String, stock: Int) =
        """{"name":"$name","stock":$stock,"dosageSchedule":{"Morning":{"hour":8,"quantity":2},"Evening":{"hour":20,"quantity":1}}}"""

    @Test
    @WithMockUser(value = "some.user")
    fun `should return empty list`() {
        val userId = UserId.random(); whenever(listMedicationsUseCase.listMedications(userId)).thenReturn(emptyList())
        mockMvc.perform(get("/api/medications").header("X-User-Id", userId.value.toString()))
            .andExpect(status().isOk()).andExpect(content().json("[]"))
    }

    @Test
    @WithMockUser(value = "some.user")
    fun `should return all user medications`() {
        val userId = UserId.random(); val medication = aMedication(userId, "Aspirin", 100)
        whenever(listMedicationsUseCase.listMedications(userId)).thenReturn(listOf(medication))
        mockMvc.perform(get("/api/medications").header("X-User-Id", userId.value.toString()).contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(medication.id.value.toString()))
            .andExpect(jsonPath("$[0].name").value("Aspirin")).andExpect(jsonPath("$[0].stock").value(100))
            .andExpect(jsonPath("$[0].dosageSchedule.Morning.quantity").value(1))
            .andExpect(jsonPath("$[0].dosageSchedule.Morning.hour").value(8))
    }

    @Test
    @WithMockUser(value = "some.user")
    fun `should create medication`() {
        val userId = UserId.random(); whenever(createMedicationUseCase.createMedication(any())).thenReturn(aMedication(userId, "Aspirin", 100))
        mockMvc.perform(post("/api/medications").with(csrf()).header("X-User-Id", userId.value.toString())
            .contentType(MediaType.APPLICATION_JSON).content(createMedicationRequest("Aspirin", 100))).andExpect(status().isCreated())
    }

    @Test
    @WithMockUser(value = "some.user")
    fun `should validate medication request`() {
        val userId = UserId.random()
        mockMvc.perform(post("/api/medications").with(csrf()).header("X-User-Id", userId.value.toString())
            .contentType(MediaType.APPLICATION_JSON).content(createMedicationRequest("", -1))).andExpect(status().isBadRequest())
    }

    @Test
    @WithMockUser(value = "some.user")
    fun `should create medication with dosage schedule`() {
        val userId = UserId.random(); whenever(createMedicationUseCase.createMedication(any())).thenReturn(aMedication(userId, "Aspirin", 100))
        mockMvc.perform(post("/api/medications").with(csrf()).header("X-User-Id", userId.value.toString())
            .contentType(MediaType.APPLICATION_JSON).content(createMedicationRequestWithSchedule("Aspirin", 100))).andExpect(status().isCreated())
        verify(createMedicationUseCase).createMedication(argThat {
            dosageSchedule.size == 2 && dosageSchedule[TimeSlot("Morning", 8)]?.quantity == 2 && dosageSchedule[TimeSlot("Evening", 20)]?.quantity == 1
        })
    }
}
