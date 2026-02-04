package info.adamdziedzic.pillstack.application

import info.adamdziedzic.pillstack.domain.model.*
import info.adamdziedzic.pillstack.domain.port.`in`.TakeDoseBatchCommand
import info.adamdziedzic.pillstack.domain.port.`in`.TakeDoseBatchUseCase
import info.adamdziedzic.pillstack.domain.port.out.MedicationRepository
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
class TakeDoseBatchUseCaseTest {

    @Mock
    private lateinit var medicationRepository: MedicationRepository

    @InjectMocks
    private lateinit var medicationManagementService: MedicationManagementService

    @Test
    fun `should decrease stock for all medications in time slot`() {
        // given
        val userId = UserId.random()
        val morning = TimeSlot("Morning", 8)
        
        val med1 = Medication(
            id = MedicationId.random(),
            userId = userId,
            name = "Aspirin",
            stock = 30,
            dosageSchedule = mapOf(morning to Dosage(2))
        )
        
        val med2 = Medication(
            id = MedicationId.random(),
            userId = userId,
            name = "Vitamin D",
            stock = 60,
            dosageSchedule = mapOf(morning to Dosage(1))
        )
        
        val command = TakeDoseBatchCommand(userId, morning)
        
        `when`(medicationRepository.findAllByUserId(userId)).thenReturn(listOf(med1, med2))
        `when`(medicationRepository.save(any())).thenAnswer { invocation ->
            invocation.getArgument(0) as Medication
        }

        // when
        val useCase: TakeDoseBatchUseCase = medicationManagementService
        val results = useCase.takeDoseBatch(command)

        // then
        assertEquals(2, results.size)
        verify(medicationRepository, times(2)).save(any())
        
        val savedMed1 = results.find { it.name == "Aspirin" }
        val savedMed2 = results.find { it.name == "Vitamin D" }
        
        assertNotNull(savedMed1)
        assertNotNull(savedMed2)
        assertEquals(28, savedMed1!!.stock) // 30 - 2
        assertEquals(59, savedMed2!!.stock) // 60 - 1
    }

    @Test
    fun `should throw exception when insufficient stock for any medication`() {
        // given
        val userId = UserId.random()
        val evening = TimeSlot("Evening", 20)
        
        val med = Medication(
            id = MedicationId.random(),
            userId = userId,
            name = "Blood Pressure Med",
            stock = 1,
            dosageSchedule = mapOf(evening to Dosage(2)) // needs 2 but only 1 available
        )
        
        val command = TakeDoseBatchCommand(userId, evening)
        
        `when`(medicationRepository.findAllByUserId(userId)).thenReturn(listOf(med))

        // when & then
        val useCase: TakeDoseBatchUseCase = medicationManagementService
        assertThrows<IllegalArgumentException> {
            useCase.takeDoseBatch(command)
        }
        
        // verify no medication was saved (transaction-like behavior)
        verify(medicationRepository, never()).save(any())
    }

    @Test
    fun `should only process medications with dosage for given time slot`() {
        // given
        val userId = UserId.random()
        val morning = TimeSlot("Morning", 8)
        val evening = TimeSlot("Evening", 20)
        
        val medMorning = Medication(
            id = MedicationId.random(),
            userId = userId,
            name = "Morning Med",
            stock = 30,
            dosageSchedule = mapOf(morning to Dosage(1))
        )
        
        val medEvening = Medication(
            id = MedicationId.random(),
            userId = userId,
            name = "Evening Med",
            stock = 30,
            dosageSchedule = mapOf(evening to Dosage(1))
        )
        
        val medBoth = Medication(
            id = MedicationId.random(),
            userId = userId,
            name = "Both Times Med",
            stock = 60,
            dosageSchedule = mapOf(
                morning to Dosage(2),
                evening to Dosage(1)
            )
        )
        
        val command = TakeDoseBatchCommand(userId, morning)
        
        `when`(medicationRepository.findAllByUserId(userId))
            .thenReturn(listOf(medMorning, medEvening, medBoth))
        `when`(medicationRepository.save(any())).thenAnswer { invocation ->
            invocation.getArgument(0) as Medication
        }

        // when
        val useCase: TakeDoseBatchUseCase = medicationManagementService
        val results = useCase.takeDoseBatch(command)

        // then
        assertEquals(2, results.size) // only morning meds processed
        verify(medicationRepository, times(2)).save(any())
        
        assertTrue(results.any { it.name == "Morning Med" && it.stock == 29 })
        assertTrue(results.any { it.name == "Both Times Med" && it.stock == 58 })
        assertFalse(results.any { it.name == "Evening Med" })
    }

    @Test
    fun `should return empty list when no medications for time slot`() {
        // given
        val userId = UserId.random()
        val morning = TimeSlot("Morning", 8)
        val evening = TimeSlot("Evening", 20)
        
        val medEvening = Medication(
            id = MedicationId.random(),
            userId = userId,
            name = "Evening Only",
            stock = 30,
            dosageSchedule = mapOf(evening to Dosage(1))
        )
        
        val command = TakeDoseBatchCommand(userId, morning)
        
        `when`(medicationRepository.findAllByUserId(userId)).thenReturn(listOf(medEvening))

        // when
        val useCase: TakeDoseBatchUseCase = medicationManagementService
        val results = useCase.takeDoseBatch(command)

        // then
        assertTrue(results.isEmpty())
        verify(medicationRepository, never()).save(any())
    }
}
