package info.adamdziedzic.pillstack.application

import info.adamdziedzic.pillstack.domain.model.*
import info.adamdziedzic.pillstack.domain.port.`in`.TakeDoseBatchCommand
import info.adamdziedzic.pillstack.domain.port.out.MedicationRepository
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.*
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.any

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
        val results = medicationManagementService.takeDoseBatch(command)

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
    fun `should skip medications with insufficient stock`() {
        val userId = UserId.random()
        val evening = TimeSlot("Evening", 20)
        val med = aMedication(userId = userId, name = "Blood Pressure Med", stock = 1, schedule = mapOf(evening to Dosage(2)))
        `when`(medicationRepository.findAllByUserId(userId)).thenReturn(listOf(med))

        val results = medicationManagementService.takeDoseBatch(TakeDoseBatchCommand(userId, evening))

        assertTrue(results.isEmpty())
        verify(medicationRepository, never()).save(any())
    }

    @Test
    fun `should take dose from sufficient medications and skip insufficient ones`() {
        val userId = UserId.random()
        val morning = TimeSlot("Morning", 8)
        val sufficient = aMedication(userId = userId, name = "Aspirin", stock = 30, schedule = mapOf(morning to Dosage(1)))
        val insufficient = aMedication(userId = userId, name = "Metformin", stock = 0, schedule = mapOf(morning to Dosage(1)))
        `when`(medicationRepository.findAllByUserId(userId)).thenReturn(listOf(sufficient, insufficient))
        `when`(medicationRepository.save(any())).thenAnswer { it.getArgument(0) as Medication }

        val results = medicationManagementService.takeDoseBatch(TakeDoseBatchCommand(userId, morning))

        assertEquals(1, results.size)
        assertEquals("Aspirin", results[0].name)
        assertEquals(29, results[0].stock)
        verify(medicationRepository, times(1)).save(any())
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
        val results = medicationManagementService.takeDoseBatch(command)

        // then
        assertEquals(2, results.size)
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
        val results = medicationManagementService.takeDoseBatch(command)

        // then
        assertTrue(results.isEmpty())
        verify(medicationRepository, never()).save(any())
    }

    private fun aMedication(
        userId: UserId = UserId.random(),
        name: String = "Aspirin",
        stock: Int = 100,
        schedule: Map<TimeSlot, Dosage> = mapOf(TimeSlot("Morning", 8) to Dosage(1))
    ) = Medication(MedicationId.random(), userId, name, stock, schedule)
}
