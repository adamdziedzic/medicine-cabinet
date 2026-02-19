package info.adamdziedzic.pillstack.application

import info.adamdziedzic.pillstack.domain.model.*
import info.adamdziedzic.pillstack.domain.port.`in`.AddStockCommand
import info.adamdziedzic.pillstack.domain.port.`in`.AddStockUseCase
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
class AddStockUseCaseTest {

    @Mock
    private lateinit var medicationRepository: MedicationRepository

    @Mock
    private lateinit var timeSlotConfigurationRepository: TimeSlotConfigurationRepository

    @InjectMocks
    private lateinit var medicationManagementService: MedicationManagementService

    @Test
    fun `should increase stock by specified amount`() {
        // given
        val medicationId = MedicationId.random()
        val userId = UserId.random()
        val existingMedication = Medication(
            id = medicationId,
            userId = userId,
            name = "Aspirin",
            stock = 10
        )
        
        val command = AddStockCommand(medicationId, 20)
        
        `when`(medicationRepository.findById(medicationId)).thenReturn(existingMedication)
        `when`(medicationRepository.save(any())).thenAnswer { invocation ->
            invocation.getArgument(0) as Medication
        }

        // when
        val useCase: AddStockUseCase = medicationManagementService
        val result = useCase.addStock(command)

        // then
        assertEquals(30, result.stock) // 10 + 20
        assertEquals("Aspirin", result.name)
        assertEquals(medicationId, result.id)
        verify(medicationRepository, times(1)).findById(medicationId)
        verify(medicationRepository, times(1)).save(any())
    }

    @Test
    fun `should throw exception when medication not found`() {
        // given
        val medicationId = MedicationId.random()
        val command = AddStockCommand(medicationId, 20)
        
        `when`(medicationRepository.findById(medicationId)).thenReturn(null)

        // when & then
        val useCase: AddStockUseCase = medicationManagementService
        assertThrows<IllegalArgumentException> {
            useCase.addStock(command)
        }
        
        verify(medicationRepository, times(1)).findById(medicationId)
        verify(medicationRepository, never()).save(any())
    }

    @Test
    fun `should handle adding zero stock`() {
        // given
        val medicationId = MedicationId.random()
        val userId = UserId.random()
        val existingMedication = Medication(
            id = medicationId,
            userId = userId,
            name = "Vitamin D",
            stock = 50
        )
        
        val command = AddStockCommand(medicationId, 0)
        
        `when`(medicationRepository.findById(medicationId)).thenReturn(existingMedication)
        `when`(medicationRepository.save(any())).thenAnswer { invocation ->
            invocation.getArgument(0) as Medication
        }

        // when
        val useCase: AddStockUseCase = medicationManagementService
        val result = useCase.addStock(command)

        // then
        assertEquals(50, result.stock) // unchanged
        verify(medicationRepository, times(1)).save(any())
    }

    @Test
    fun `should reject negative stock addition`() {
        // given
        val medicationId = MedicationId.random()
        val userId = UserId.random()
        val existingMedication = Medication(
            id = medicationId,
            userId = userId,
            name = "Aspirin",
            stock = 10
        )
        
        val command = AddStockCommand(medicationId, -5)
        
        `when`(medicationRepository.findById(medicationId)).thenReturn(existingMedication)

        // when & then
        val useCase: AddStockUseCase = medicationManagementService
        assertThrows<IllegalArgumentException> {
            useCase.addStock(command)
        }
        
        verify(medicationRepository, never()).save(any())
    }
}
