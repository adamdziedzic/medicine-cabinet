package info.adamdziedzic.pillstack

import info.adamdziedzic.pillstack.domain.model.Dosage
import info.adamdziedzic.pillstack.domain.model.TimeSlot
import info.adamdziedzic.pillstack.domain.model.UserId
import info.adamdziedzic.pillstack.domain.port.`in`.CreateMedicationCommand
import info.adamdziedzic.pillstack.domain.port.`in`.CreateMedicationUseCase
import info.adamdziedzic.pillstack.domain.port.`in`.ListMedicationsUseCase
import info.adamdziedzic.pillstack.domain.port.`in`.TakeDoseBatchCommand
import info.adamdziedzic.pillstack.domain.port.`in`.TakeDoseBatchUseCase
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest

@SpringBootTest(classes = [PillStackTestApplication::class])
class PillStackApplicationSmokeTest {

    @Autowired private lateinit var createMedicationUseCase: CreateMedicationUseCase
    @Autowired private lateinit var takeDoseBatchUseCase: TakeDoseBatchUseCase
    @Autowired private lateinit var listMedicationsUseCase: ListMedicationsUseCase

    @Test
    fun `context loads`() {
        assertThat(createMedicationUseCase).isNotNull()
        assertThat(takeDoseBatchUseCase).isNotNull()
        assertThat(listMedicationsUseCase).isNotNull()
    }

    @Test
    fun `full flow - create medication, take dose, verify stock decreased`() {
        val userId = UserId.random()
        val morningSlot = TimeSlot("Morning", 8)
        val schedule = mapOf(morningSlot to Dosage(2))

        val created = createMedicationUseCase.createMedication(
            CreateMedicationCommand(userId, "Aspirin", 100, schedule)
        )
        assertThat(created.stock).isEqualTo(100)

        takeDoseBatchUseCase.takeDoseBatch(TakeDoseBatchCommand(userId, morningSlot))

        val medications = listMedicationsUseCase.listMedications(userId)
        assertThat(medications).hasSize(1)
        assertThat(medications[0].stock).isEqualTo(98)
    }
}
