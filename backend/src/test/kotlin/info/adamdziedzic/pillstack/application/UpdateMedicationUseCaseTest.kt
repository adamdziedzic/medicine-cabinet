package info.adamdziedzic.pillstack.application

import info.adamdziedzic.pillstack.domain.model.*
import info.adamdziedzic.pillstack.domain.port.`in`.UpdateMedicationCommand
import info.adamdziedzic.pillstack.domain.port.`in`.RecordEventCommand
import info.adamdziedzic.pillstack.domain.port.`in`.RecordEventUseCase
import info.adamdziedzic.pillstack.domain.port.out.MedicationRepository
import info.adamdziedzic.pillstack.domain.port.out.TimeSlotConfigurationRepository
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.*
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.any

@ExtendWith(MockitoExtension::class)
class UpdateMedicationUseCaseTest {

    @Mock private lateinit var medicationRepository: MedicationRepository
    @Mock private lateinit var timeSlotConfigurationRepository: TimeSlotConfigurationRepository
    @Mock private lateinit var recordEventUseCase: RecordEventUseCase
    @InjectMocks private lateinit var service: MedicationManagementService

    private val userId = UserId.random()

    private fun aMedication(name: String = "Aspirin", stock: Int = 10, id: MedicationId = MedicationId.random()) =
        Medication(id, userId, name, stock)

    @Test
    fun `should update medication details`() {
        val existing = aMedication()
        `when`(medicationRepository.findById(existing.id)).thenReturn(existing)
        `when`(medicationRepository.findAllByUserId(userId)).thenReturn(listOf(existing))
        `when`(medicationRepository.save(any())).thenAnswer { it.getArgument(0) as Medication }

        val command = UpdateMedicationCommand(
            userId, existing.id, "Aspiryna", 42,
            mapOf("Morning" to Dosage(2)), "500 mg", 30
        )
        val result = service.updateMedication(command)

        assertEquals("Aspiryna", result.name)
        assertEquals(42, result.stock)
        assertEquals(Dosage(2), result.dosageSchedule["Morning"])
        assertEquals("500 mg", result.dose)
        assertEquals(30, result.packageSize)
        assertEquals(existing.id, result.id)
    }

    @Test
    fun `should record edit event with stock change`() {
        val existing = aMedication(stock = 10)
        `when`(medicationRepository.findById(existing.id)).thenReturn(existing)
        `when`(medicationRepository.findAllByUserId(userId)).thenReturn(listOf(existing))
        `when`(medicationRepository.save(any())).thenAnswer { it.getArgument(0) as Medication }

        service.updateMedication(UpdateMedicationCommand(userId, existing.id, "Aspirin", 40))

        val captor = org.mockito.kotlin.argumentCaptor<RecordEventCommand>()
        verify(recordEventUseCase).record(captor.capture())
        assertEquals(EventType.EDIT, captor.firstValue.eventType)
        assertTrue(captor.firstValue.description.contains("10"))
        assertTrue(captor.firstValue.description.contains("40"))
    }

    @Test
    fun `should reject duplicate name from another medication`() {
        val existing = aMedication("Aspirin")
        val other = aMedication("Ibuprofen")
        `when`(medicationRepository.findById(existing.id)).thenReturn(existing)
        `when`(medicationRepository.findAllByUserId(userId)).thenReturn(listOf(existing, other))

        assertThrows<DuplicateMedicationNameException> {
            service.updateMedication(UpdateMedicationCommand(userId, existing.id, "Ibuprofen", 10))
        }
        verify(medicationRepository, never()).save(any())
    }

    @Test
    fun `should reject update of medication owned by another user`() {
        val foreign = Medication(MedicationId.random(), UserId.random(), "Aspirin", 10)
        `when`(medicationRepository.findById(foreign.id)).thenReturn(foreign)

        assertThrows<IllegalArgumentException> {
            service.updateMedication(UpdateMedicationCommand(userId, foreign.id, "Aspirin", 10))
        }
        verify(medicationRepository, never()).save(any())
    }

    @Test
    fun `should reject update of non-existent medication`() {
        val id = MedicationId.random()
        `when`(medicationRepository.findById(id)).thenReturn(null)

        assertThrows<IllegalArgumentException> {
            service.updateMedication(UpdateMedicationCommand(userId, id, "Aspirin", 10))
        }
    }
}
