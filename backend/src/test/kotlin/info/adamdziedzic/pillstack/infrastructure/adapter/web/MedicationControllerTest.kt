package info.adamdziedzic.pillstack.infrastructure.adapter.web

import info.adamdziedzic.pillstack.domain.model.Dosage
import info.adamdziedzic.pillstack.domain.model.Medication
import info.adamdziedzic.pillstack.domain.model.MedicationId
import info.adamdziedzic.pillstack.domain.model.UserId
import info.adamdziedzic.pillstack.domain.port.`in`.AddStockCommand
import info.adamdziedzic.pillstack.domain.port.`in`.AddStockUseCase
import info.adamdziedzic.pillstack.domain.port.`in`.CreateMedicationUseCase
import info.adamdziedzic.pillstack.domain.port.`in`.ListMedicationsUseCase
import info.adamdziedzic.pillstack.application.DuplicateMedicationNameException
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

    @MockitoBean
    private lateinit var addStockUseCase: AddStockUseCase

    private fun aMedication(userId: UserId, name: String, stock: Int) = Medication(
        id = MedicationId.random(), userId = userId, name = name, stock = stock,
        dosageSchedule = mapOf("Morning" to Dosage(1))
    )

    private fun createMedicationRequest(name: String, stock: Int) =
        """{"name":"$name","stock":$stock}"""

    private fun createMedicationRequestWithSchedule(name: String, stock: Int) =
        """{"name":"$name","stock":$stock,"dosageSchedule":{"Morning":2,"Evening":1}}"""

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
            dosageSchedule.size == 2 && dosageSchedule["Morning"]?.quantity == 2 && dosageSchedule["Evening"]?.quantity == 1
        })
    }

    @Test
    @WithMockUser(value = "some.user")
    fun `should add stock to medication`() {
        val userId = UserId.random(); val medId = MedicationId.random()
        val updated = Medication(medId, userId, "Aspirin", 130, mapOf("Morning" to Dosage(1)))
        whenever(addStockUseCase.addStock(any())).thenReturn(updated)
        mockMvc.perform(post("/api/medications/${medId.value}/stock").with(csrf()).header("X-User-Id", userId.value.toString())
            .contentType(MediaType.APPLICATION_JSON).content("""{"amount":30}""")).andExpect(status().isOk())
        verify(addStockUseCase).addStock(argThat { medicationId == medId && amount == 30 })
    }

    @Test
    @WithMockUser(value = "some.user")
    fun `should return 404 when adding stock to non-existent medication`() {
        val userId = UserId.random(); val medId = MedicationId.random()
        whenever(addStockUseCase.addStock(any())).thenThrow(IllegalArgumentException("Medication not found"))
        mockMvc.perform(post("/api/medications/${medId.value}/stock").with(csrf()).header("X-User-Id", userId.value.toString())
            .contentType(MediaType.APPLICATION_JSON).content("""{"amount":30}""")).andExpect(status().isNotFound())
    }

    @Test
    @WithMockUser(value = "some.user")
    fun `should reject duplicate medication name with 409`() {
        val userId = UserId.random()
        whenever(createMedicationUseCase.createMedication(any())).thenThrow(DuplicateMedicationNameException("Aspirin"))
        mockMvc.perform(post("/api/medications").with(csrf()).header("X-User-Id", userId.value.toString())
            .contentType(MediaType.APPLICATION_JSON).content(createMedicationRequest("Aspirin", 100)))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.error").value("Medication with name 'Aspirin' already exists for this user"))
    }
}
