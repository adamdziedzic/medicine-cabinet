package info.adamdziedzic.pillstack.application

import info.adamdziedzic.pillstack.domain.model.*
import info.adamdziedzic.pillstack.domain.port.`in`.SkipDoseBatchCommand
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

@ExtendWith(MockitoExtension::class)
class SkipDoseBatchUseCaseTest {

    @Mock
    private lateinit var medicationRepository: MedicationRepository

    @Mock
    private lateinit var timeSlotConfigurationRepository: TimeSlotConfigurationRepository

    @InjectMocks
    private lateinit var medicationManagementService: MedicationManagementService

    @Test
    fun `should return medications for slot without modifying stock`() {
        val userId = UserId.random()
        val med1 = aMedication(userId = userId, name = "Aspirin", stock = 30, schedule = mapOf("Morning" to Dosage(2)))
        val med2 = aMedication(userId = userId, name = "Vitamin D", stock = 60, schedule = mapOf("Morning" to Dosage(1)))
        `when`(medicationRepository.findAllByUserId(userId)).thenReturn(listOf(med1, med2))

        val results = medicationManagementService.skipDoseBatch(SkipDoseBatchCommand(userId, "Morning"))

        assertEquals(2, results.size)
        assertEquals(30, results.find { it.name == "Aspirin" }!!.stock)
        assertEquals(60, results.find { it.name == "Vitamin D" }!!.stock)
        verify(medicationRepository, never()).save(any())
    }

    @Test
    fun `should return empty list when no medications for slot`() {
        val userId = UserId.random()
        val medEvening = aMedication(userId = userId, schedule = mapOf("Evening" to Dosage(1)))
        `when`(medicationRepository.findAllByUserId(userId)).thenReturn(listOf(medEvening))

        val results = medicationManagementService.skipDoseBatch(SkipDoseBatchCommand(userId, "Morning"))

        assertTrue(results.isEmpty())
    }

    private fun aMedication(
        userId: UserId = UserId.random(),
        name: String = "Aspirin",
        stock: Int = 100,
        schedule: Map<String, Dosage> = mapOf("Morning" to Dosage(1))
    ) = Medication(MedicationId.random(), userId, name, stock, schedule)
}
