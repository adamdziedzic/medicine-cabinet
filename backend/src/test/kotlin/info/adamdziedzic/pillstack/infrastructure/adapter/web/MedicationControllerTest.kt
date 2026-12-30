package info.adamdziedzic.pillstack.infrastructure.adapter.web

import info.adamdziedzic.pillstack.domain.model.Dosage
import info.adamdziedzic.pillstack.domain.model.Medication
import info.adamdziedzic.pillstack.domain.model.MedicationId
import info.adamdziedzic.pillstack.domain.model.UserId
import info.adamdziedzic.pillstack.domain.port.`in`.AddStockUseCase
import info.adamdziedzic.pillstack.domain.port.`in`.CreateMedicationUseCase
import info.adamdziedzic.pillstack.domain.port.`in`.ListMedicationsUseCase
import info.adamdziedzic.pillstack.domain.port.`in`.UpdateMedicationUseCase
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
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.content
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf

private const val TEST_USER_ID = "00000000-0000-0000-0000-000000000001"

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

    @MockitoBean
    private lateinit var updateMedicationUseCase: UpdateMedicationUseCase

    private val userId = UserId.fromString(TEST_USER_ID)

    private fun aMedication(name: String, stock: Int) = Medication(
        id = MedicationId.random(), userId = userId, name = name, stock = stock,
        dosageSchedule = mapOf("Morning" to Dosage(1)), dose = "500 mg", packageSize = 30
    )

    @Test
    @WithMockUser(username = TEST_USER_ID)
    fun `should return empty list`() {
        whenever(listMedicationsUseCase.listMedications(userId)).thenReturn(emptyList())
        mockMvc.perform(get("/api/medications"))
            .andExpect(status().isOk()).andExpect(content().json("[]"))
    }

    @Test
    @WithMockUser(username = TEST_USER_ID)
    fun `should return all user medications`() {
        val medication = aMedication("Aspirin", 100)
        whenever(listMedicationsUseCase.listMedications(userId)).thenReturn(listOf(medication))
        mockMvc.perform(get("/api/medications").contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(medication.id.value.toString()))
            .andExpect(jsonPath("$[0].name").value("Aspirin")).andExpect(jsonPath("$[0].stock").value(100))
            .andExpect(jsonPath("$[0].dosageSchedule.Morning.quantity").value(1))
            .andExpect(jsonPath("$[0].dose").value("500 mg"))
            .andExpect(jsonPath("$[0].packageSize").value(30))
    }

    @Test
    @WithMockUser(username = TEST_USER_ID)
    fun `should expose days remaining based on daily consumption`() {
        val medication = Medication(
            id = MedicationId.random(), userId = userId, name = "Aspirin", stock = 30,
            dosageSchedule = mapOf("Morning" to Dosage(2))
        )
        whenever(listMedicationsUseCase.listMedications(userId)).thenReturn(listOf(medication))
        mockMvc.perform(get("/api/medications"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].daysRemaining").value(15))
    }

    @Test
    @WithMockUser(username = TEST_USER_ID)
    fun `should return null days remaining when no dosage schedule`() {
        val medication = Medication(MedicationId.random(), userId, "Aspirin", 30)
        whenever(listMedicationsUseCase.listMedications(userId)).thenReturn(listOf(medication))
        mockMvc.perform(get("/api/medications"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].daysRemaining").value(org.hamcrest.Matchers.nullValue()))
    }

    @Test
    @WithMockUser(username = TEST_USER_ID)
    fun `should create medication`() {
        whenever(createMedicationUseCase.createMedication(any())).thenReturn(aMedication("Aspirin", 100))
        mockMvc.perform(post("/api/medications").with(csrf())
            .contentType(MediaType.APPLICATION_JSON).content("""{"name":"Aspirin","stock":100}"""))
            .andExpect(status().isCreated())
    }

    @Test
    @WithMockUser(username = TEST_USER_ID)
    fun `should validate medication request`() {
        mockMvc.perform(post("/api/medications").with(csrf())
            .contentType(MediaType.APPLICATION_JSON).content("""{"name":"","stock":-1}"""))
            .andExpect(status().isBadRequest())
    }

    @Test
    @WithMockUser(username = TEST_USER_ID)
    fun `should create medication with dosage schedule`() {
        whenever(createMedicationUseCase.createMedication(any())).thenReturn(aMedication("Aspirin", 100))
        mockMvc.perform(post("/api/medications").with(csrf())
            .contentType(MediaType.APPLICATION_JSON).content("""{"name":"Aspirin","stock":100,"dosageSchedule":{"Morning":2,"Evening":1}}"""))
            .andExpect(status().isCreated())
        verify(createMedicationUseCase).createMedication(argThat {
            dosageSchedule.size == 2 && dosageSchedule["Morning"]?.quantity == 2 && dosageSchedule["Evening"]?.quantity == 1
        })
    }

    @Test
    @WithMockUser(username = TEST_USER_ID)
    fun `should add stock to medication`() {
        val medId = MedicationId.random()
        val updated = Medication(medId, userId, "Aspirin", 130, mapOf("Morning" to Dosage(1)))
        whenever(addStockUseCase.addStock(any())).thenReturn(updated)
        mockMvc.perform(post("/api/medications/${medId.value}/stock").with(csrf())
            .contentType(MediaType.APPLICATION_JSON).content("""{"amount":30}"""))
            .andExpect(status().isOk())
        verify(addStockUseCase).addStock(argThat {
            medicationId == medId && amount == 30 && userId == this@MedicationControllerTest.userId
        })
    }

    @Test
    @WithMockUser(username = TEST_USER_ID)
    fun `should return 404 when adding stock to non-existent medication`() {
        val medId = MedicationId.random()
        whenever(addStockUseCase.addStock(any())).thenThrow(IllegalArgumentException("Medication not found"))
        mockMvc.perform(post("/api/medications/${medId.value}/stock").with(csrf())
            .contentType(MediaType.APPLICATION_JSON).content("""{"amount":30}"""))
            .andExpect(status().isNotFound())
    }

    @Test
    @WithMockUser(username = TEST_USER_ID)
    fun `should reject duplicate medication name with 409`() {
        whenever(createMedicationUseCase.createMedication(any())).thenThrow(DuplicateMedicationNameException("Aspirin"))
        mockMvc.perform(post("/api/medications").with(csrf())
            .contentType(MediaType.APPLICATION_JSON).content("""{"name":"Aspirin","stock":100}"""))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.error").value("Medication with name 'Aspirin' already exists for this user"))
    }

    @Test
    @WithMockUser(username = TEST_USER_ID)
    fun `should create medication with dose and package size`() {
        whenever(createMedicationUseCase.createMedication(any())).thenReturn(aMedication("Aspirin", 100))
        mockMvc.perform(post("/api/medications").with(csrf())
            .contentType(MediaType.APPLICATION_JSON).content("""{"name":"Aspirin","stock":100,"dose":"500 mg","packageSize":30}"""))
            .andExpect(status().isCreated())
        verify(createMedicationUseCase).createMedication(argThat {
            dose == "500 mg" && packageSize == 30
        })
    }

    @Test
    @WithMockUser(username = TEST_USER_ID)
    fun `should update medication`() {
        val medId = MedicationId.random()
        whenever(updateMedicationUseCase.updateMedication(any())).thenReturn(aMedication("Aspirin", 50))
        mockMvc.perform(put("/api/medications/${medId.value}").with(csrf())
            .contentType(MediaType.APPLICATION_JSON)
            .content("""{"name":"Aspirin","stock":50,"dose":"500 mg","packageSize":30,"dosageSchedule":{"Morning":2}}"""))
            .andExpect(status().isOk())
        verify(updateMedicationUseCase).updateMedication(argThat {
            medicationId == medId && name == "Aspirin" && stock == 50 && dose == "500 mg" &&
                packageSize == 30 && dosageSchedule["Morning"]?.quantity == 2
        })
    }

    @Test
    @WithMockUser(username = TEST_USER_ID)
    fun `should return 404 when updating non-existent medication`() {
        val medId = MedicationId.random()
        whenever(updateMedicationUseCase.updateMedication(any())).thenThrow(IllegalArgumentException("Medication not found"))
        mockMvc.perform(put("/api/medications/${medId.value}").with(csrf())
            .contentType(MediaType.APPLICATION_JSON).content("""{"name":"Aspirin","stock":50}"""))
            .andExpect(status().isNotFound())
    }

    @Test
    @WithMockUser(username = TEST_USER_ID)
    fun `should reject update with blank name`() {
        val medId = MedicationId.random()
        mockMvc.perform(put("/api/medications/${medId.value}").with(csrf())
            .contentType(MediaType.APPLICATION_JSON).content("""{"name":"","stock":50}"""))
            .andExpect(status().isBadRequest())
    }
}
