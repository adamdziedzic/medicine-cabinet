package info.adamdziedzic.pillstack.application

import info.adamdziedzic.pillstack.domain.model.*
import info.adamdziedzic.pillstack.domain.port.`in`.AddStockCommand
import info.adamdziedzic.pillstack.domain.port.`in`.AddStockUseCase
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
class AddStockUseCaseTest {

    @Mock
    private lateinit var medicationRepository: MedicationRepository

    @Mock
    private lateinit var timeSlotConfigurationRepository: TimeSlotConfigurationRepository

    @Mock
    private lateinit var recordEventUseCase: RecordEventUseCase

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
        
        val command = AddStockCommand(userId, medicationId, 20)
        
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
        val userId = UserId.random()
        val command = AddStockCommand(userId, medicationId, 20)
        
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
        
        val command = AddStockCommand(userId, medicationId, 0)
        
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
        
        val command = AddStockCommand(userId, medicationId, -5)
        
        `when`(medicationRepository.findById(medicationId)).thenReturn(existingMedication)

        // when & then
        val useCase: AddStockUseCase = medicationManagementService
        assertThrows<IllegalArgumentException> {
            useCase.addStock(command)
        }
        
        verify(medicationRepository, never()).save(any())
    }

    @Test
    fun `should record audit event when adding stock`() {
        val medicationId = MedicationId.random()
        val userId = UserId.random()
        val medication = Medication(id = medicationId, userId = userId, name = "Aspirin", stock = 10)
        `when`(medicationRepository.findById(medicationId)).thenReturn(medication)
        `when`(medicationRepository.save(any())).thenAnswer { it.getArgument(0) as Medication }

        medicationManagementService.addStock(AddStockCommand(userId, medicationId, 20))

        val captor = argumentCaptor<RecordEventCommand>()
        verify(recordEventUseCase).record(captor.capture())
        assertEquals(EventType.PURCHASE, captor.firstValue.eventType)
        assertEquals(userId, captor.firstValue.userId)
        assertNull(captor.firstValue.slotName)
    }

    @Test
    fun `should reject stock change for medication owned by another user`() {
        val medicationId = MedicationId.random()
        val foreignMedication = Medication(id = medicationId, userId = UserId.random(), name = "Aspirin", stock = 10)
        `when`(medicationRepository.findById(medicationId)).thenReturn(foreignMedication)

        assertThrows<IllegalArgumentException> {
            medicationManagementService.addStock(AddStockCommand(UserId.random(), medicationId, 20))
        }

        verify(medicationRepository, never()).save(any())
        verify(recordEventUseCase, never()).record(any())
    }
}
