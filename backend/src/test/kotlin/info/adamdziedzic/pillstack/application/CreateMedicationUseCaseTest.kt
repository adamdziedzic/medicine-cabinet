package info.adamdziedzic.pillstack.application

import info.adamdziedzic.pillstack.domain.model.*
import info.adamdziedzic.pillstack.domain.port.`in`.CreateMedicationCommand
import info.adamdziedzic.pillstack.domain.port.`in`.CreateMedicationUseCase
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
import org.mockito.kotlin.argumentCaptor

@ExtendWith(MockitoExtension::class)
class CreateMedicationUseCaseTest {

    @Mock
    private lateinit var medicationRepository: MedicationRepository

    @Mock
    private lateinit var timeSlotConfigurationRepository: TimeSlotConfigurationRepository

    @Mock
    private lateinit var recordEventUseCase: RecordEventUseCase

    @InjectMocks
    private lateinit var medicationManagementService: MedicationManagementService

    @Test
    fun `should save medication to repository`() {
        val userId = UserId.random()
        val command = CreateMedicationCommand(userId = userId, name = "Aspirin", stock = 30)
        val medicationCaptor = argumentCaptor<Medication>()
        `when`(medicationRepository.save(medicationCaptor.capture())).thenAnswer { medicationCaptor.firstValue }

        val result = (medicationManagementService as CreateMedicationUseCase).createMedication(command)

        verify(medicationRepository, times(1)).save(any())
        assertEquals("Aspirin", result.name)
        assertEquals(30, result.stock)
        assertEquals(userId, result.userId)
    }

    @Test
    fun `should return created medication with generated id`() {
        val userId = UserId.random()
        val command = CreateMedicationCommand(userId = userId, name = "Vitamin D", stock = 60, dosageSchedule = mapOf("Morning" to Dosage(2)))
        `when`(medicationRepository.save(any())).thenAnswer { it.getArgument(0) as Medication }

        val result = (medicationManagementService as CreateMedicationUseCase).createMedication(command)

        assertNotNull(result.id)
        assertEquals("Vitamin D", result.name)
        assertEquals(1, result.dosageSchedule.size)
        assertTrue(result.dosageSchedule.containsKey("Morning"))
    }

    @Test
    fun `should preserve dosage schedule when creating medication`() {
        val schedule = mapOf("Morning" to Dosage(1), "Evening" to Dosage(2))
        val command = CreateMedicationCommand(userId = UserId.random(), name = "Blood Pressure Med", stock = 45, dosageSchedule = schedule)
        `when`(medicationRepository.save(any())).thenAnswer { it.getArgument(0) as Medication }

        val result = (medicationManagementService as CreateMedicationUseCase).createMedication(command)

        assertEquals(2, result.dosageSchedule.size)
        assertEquals(Dosage(1), result.dosageSchedule["Morning"])
        assertEquals(Dosage(2), result.dosageSchedule["Evening"])
        assertEquals(3, result.calculateDailyConsumption())
    }

    @Test
    fun `should record creation event in audit log`() {
        val userId = UserId.random()
        val command = CreateMedicationCommand(userId = userId, name = "Aspirin", stock = 30)
        `when`(medicationRepository.save(any())).thenAnswer { it.getArgument(0) as Medication }

        medicationManagementService.createMedication(command)

        val captor = argumentCaptor<RecordEventCommand>()
        verify(recordEventUseCase).record(captor.capture())
        assertEquals(userId, captor.firstValue.userId)
        assertEquals(EventType.CREATE, captor.firstValue.eventType)
        assertTrue(captor.firstValue.description.contains("Aspirin"))
    }

    @Test
    fun `should reject duplicate medication name for same user`() {
        val userId = UserId.random()
        val existing = Medication(MedicationId.random(), userId, "Aspirin", 50, emptyMap())
        `when`(medicationRepository.findAllByUserId(userId)).thenReturn(listOf(existing))
        val command = CreateMedicationCommand(userId = userId, name = "Aspirin", stock = 30)

        val ex = assertThrows<DuplicateMedicationNameException> { medicationManagementService.createMedication(command) }
        assertEquals("Aspirin", ex.medicationName)
    }
}
