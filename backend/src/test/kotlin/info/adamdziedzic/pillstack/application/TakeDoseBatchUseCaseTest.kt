package info.adamdziedzic.pillstack.application

import info.adamdziedzic.pillstack.domain.model.*
import info.adamdziedzic.pillstack.domain.port.`in`.RecordEventCommand
import info.adamdziedzic.pillstack.domain.port.`in`.RecordEventUseCase
import info.adamdziedzic.pillstack.domain.port.`in`.TakeDoseBatchCommand
import info.adamdziedzic.pillstack.domain.port.out.MedicationRepository
import info.adamdziedzic.pillstack.domain.port.out.TimeSlotConfigurationRepository
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.*
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.any
import org.mockito.kotlin.argumentCaptor

@ExtendWith(MockitoExtension::class)
class TakeDoseBatchUseCaseTest {

    @Mock
    private lateinit var medicationRepository: MedicationRepository

    @Mock
    private lateinit var timeSlotConfigurationRepository: TimeSlotConfigurationRepository

    @Mock
    private lateinit var recordEventUseCase: RecordEventUseCase

    @InjectMocks
    private lateinit var medicationManagementService: MedicationManagementService

    @Test
    fun `should decrease stock for all medications in slot`() {
        val userId = UserId.random()
        val med1 = aMedication(userId = userId, name = "Aspirin", stock = 30, schedule = mapOf("Morning" to Dosage(2)))
        val med2 = aMedication(userId = userId, name = "Vitamin D", stock = 60, schedule = mapOf("Morning" to Dosage(1)))
        `when`(medicationRepository.findAllByUserId(userId)).thenReturn(listOf(med1, med2))
        `when`(medicationRepository.save(any())).thenAnswer { it.getArgument(0) as Medication }

        val results = medicationManagementService.takeDoseBatch(TakeDoseBatchCommand(userId, "Morning"))

        assertEquals(2, results.size)
        verify(medicationRepository, times(2)).save(any())
        assertEquals(28, results.find { it.name == "Aspirin" }!!.stock)
        assertEquals(59, results.find { it.name == "Vitamin D" }!!.stock)
    }

    @Test
    fun `should skip medications with insufficient stock`() {
        val userId = UserId.random()
        val med = aMedication(userId = userId, name = "Blood Pressure Med", stock = 1, schedule = mapOf("Evening" to Dosage(2)))
        `when`(medicationRepository.findAllByUserId(userId)).thenReturn(listOf(med))

        val results = medicationManagementService.takeDoseBatch(TakeDoseBatchCommand(userId, "Evening"))

        assertTrue(results.isEmpty())
        verify(medicationRepository, never()).save(any())
    }

    @Test
    fun `should take dose from sufficient medications and skip insufficient ones`() {
        val userId = UserId.random()
        val sufficient = aMedication(userId = userId, name = "Aspirin", stock = 30, schedule = mapOf("Morning" to Dosage(1)))
        val insufficient = aMedication(userId = userId, name = "Metformin", stock = 0, schedule = mapOf("Morning" to Dosage(1)))
        `when`(medicationRepository.findAllByUserId(userId)).thenReturn(listOf(sufficient, insufficient))
        `when`(medicationRepository.save(any())).thenAnswer { it.getArgument(0) as Medication }

        val results = medicationManagementService.takeDoseBatch(TakeDoseBatchCommand(userId, "Morning"))

        assertEquals(1, results.size)
        assertEquals("Aspirin", results[0].name)
        assertEquals(29, results[0].stock)
    }

    @Test
    fun `should only process medications with dosage for given slot`() {
        val userId = UserId.random()
        val medMorning = aMedication(userId = userId, name = "Morning Med", stock = 30, schedule = mapOf("Morning" to Dosage(1)))
        val medEvening = aMedication(userId = userId, name = "Evening Med", stock = 30, schedule = mapOf("Evening" to Dosage(1)))
        val medBoth = aMedication(userId = userId, name = "Both Times Med", stock = 60, schedule = mapOf("Morning" to Dosage(2), "Evening" to Dosage(1)))
        `when`(medicationRepository.findAllByUserId(userId)).thenReturn(listOf(medMorning, medEvening, medBoth))
        `when`(medicationRepository.save(any())).thenAnswer { it.getArgument(0) as Medication }

        val results = medicationManagementService.takeDoseBatch(TakeDoseBatchCommand(userId, "Morning"))

        assertEquals(2, results.size)
        assertTrue(results.any { it.name == "Morning Med" && it.stock == 29 })
        assertTrue(results.any { it.name == "Both Times Med" && it.stock == 58 })
        assertFalse(results.any { it.name == "Evening Med" })
    }

    @Test
    fun `should return empty list when no medications for slot`() {
        val userId = UserId.random()
        val medEvening = aMedication(userId = userId, name = "Evening Only", stock = 30, schedule = mapOf("Evening" to Dosage(1)))
        `when`(medicationRepository.findAllByUserId(userId)).thenReturn(listOf(medEvening))

        val results = medicationManagementService.takeDoseBatch(TakeDoseBatchCommand(userId, "Morning"))

        assertTrue(results.isEmpty())
        verify(medicationRepository, never()).save(any())
    }

    @Test
    fun `should record audit event when taking dose batch`() {
        val userId = UserId.random()
        val med = aMedication(userId = userId, name = "Aspirin", stock = 30, schedule = mapOf("Morning" to Dosage(2)))
        `when`(medicationRepository.findAllByUserId(userId)).thenReturn(listOf(med))
        `when`(medicationRepository.save(any())).thenAnswer { it.getArgument(0) as Medication }

        medicationManagementService.takeDoseBatch(TakeDoseBatchCommand(userId, "Morning"))

        val captor = argumentCaptor<RecordEventCommand>()
        verify(recordEventUseCase).record(captor.capture())
        assertEquals(EventType.TAKE, captor.firstValue.eventType)
        assertEquals("Morning", captor.firstValue.slotName)
        assertEquals(userId, captor.firstValue.userId)
    }

    @Test
    fun `should not record audit event when no medications taken`() {
        val userId = UserId.random()
        `when`(medicationRepository.findAllByUserId(userId)).thenReturn(emptyList())

        medicationManagementService.takeDoseBatch(TakeDoseBatchCommand(userId, "Morning"))

        verify(recordEventUseCase, never()).record(any())
    }

    private fun aMedication(
        userId: UserId = UserId.random(),
        name: String = "Aspirin",
        stock: Int = 100,
        schedule: Map<String, Dosage> = mapOf("Morning" to Dosage(1))
    ) = Medication(MedicationId.random(), userId, name, stock, schedule)
}
