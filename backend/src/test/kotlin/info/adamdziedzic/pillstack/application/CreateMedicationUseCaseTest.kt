package info.adamdziedzic.pillstack.application

import info.adamdziedzic.pillstack.domain.model.*
import info.adamdziedzic.pillstack.domain.port.`in`.CreateMedicationCommand
import info.adamdziedzic.pillstack.domain.port.`in`.CreateMedicationUseCase
import info.adamdziedzic.pillstack.domain.port.out.MedicationRepository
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
class CreateMedicationUseCaseTest {

    @Mock
    private lateinit var medicationRepository: MedicationRepository

    @InjectMocks
    private lateinit var medicationManagementService: MedicationManagementService

    @Test
    fun `should save medication to repository`() {
        // given
        val userId = UserId.random()
        val command = CreateMedicationCommand(
            userId = userId,
            name = "Aspirin",
            stock = 30,
            dosageSchedule = emptyMap()
        )

        val medicationCaptor = argumentCaptor<Medication>()
        `when`(medicationRepository.save(medicationCaptor.capture())).thenAnswer { 
            medicationCaptor.firstValue 
        }

        // when
        val useCase: CreateMedicationUseCase = medicationManagementService
        val result = useCase.createMedication(command)

        // then
        verify(medicationRepository, times(1)).save(any())
        assertNotNull(result)
        assertEquals("Aspirin", result.name)
        assertEquals(30, result.stock)
        assertEquals(userId, result.userId)
    }

    @Test
    fun `should return created medication with generated id`() {
        // given
        val userId = UserId.random()
        val dosageSchedule = mapOf(
            TimeSlot("Morning", 8) to Dosage(2)
        )
        val command = CreateMedicationCommand(
            userId = userId,
            name = "Vitamin D",
            stock = 60,
            dosageSchedule = dosageSchedule
        )

        `when`(medicationRepository.save(any())).thenAnswer { invocation ->
            invocation.getArgument(0) as Medication
        }

        // when
        val useCase: CreateMedicationUseCase = medicationManagementService
        val result = useCase.createMedication(command)

        // then
        assertNotNull(result.id)
        assertEquals("Vitamin D", result.name)
        assertEquals(60, result.stock)
        assertEquals(1, result.dosageSchedule.size)
        assertTrue(result.dosageSchedule.containsKey(TimeSlot("Morning", 8)))
    }

    @Test
    fun `should preserve dosage schedule when creating medication`() {
        // given
        val morning = TimeSlot("Morning", 8)
        val evening = TimeSlot("Evening", 20)
        val dosageSchedule = mapOf(
            morning to Dosage(1),
            evening to Dosage(2)
        )
        val command = CreateMedicationCommand(
            userId = UserId.random(),
            name = "Blood Pressure Med",
            stock = 45,
            dosageSchedule = dosageSchedule
        )

        `when`(medicationRepository.save(any())).thenAnswer { invocation ->
            invocation.getArgument(0) as Medication
        }

        // when
        val useCase: CreateMedicationUseCase = medicationManagementService
        val result = useCase.createMedication(command)

        // then
        assertEquals(2, result.dosageSchedule.size)
        assertEquals(Dosage(1), result.dosageSchedule[morning])
        assertEquals(Dosage(2), result.dosageSchedule[evening])
        assertEquals(3, result.calculateDailyConsumption())
    }
}
