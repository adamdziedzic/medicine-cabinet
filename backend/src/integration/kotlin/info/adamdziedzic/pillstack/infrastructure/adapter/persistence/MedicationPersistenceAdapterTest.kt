package info.adamdziedzic.pillstack.infrastructure.adapter.persistence

import info.adamdziedzic.pillstack.domain.model.*
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import org.springframework.context.annotation.Import
import org.springframework.test.context.ActiveProfiles

@DataJpaTest
@ActiveProfiles("test")
@Import(MedicationPersistenceAdapter::class)
class MedicationPersistenceAdapterTest {

    @Autowired
    private lateinit var medicationRepository: MedicationPersistenceAdapter

    @Autowired
    private lateinit var springDataRepository: SpringDataMedicationRepository

    @Test
    fun `should save and load medication with full round-trip`() {
        // Given
        val userId = UserId.random()
        val medication = Medication(
            id = MedicationId.random(),
            userId = userId,
            name = "Aspirin",
            stock = 100,
            dosageSchedule = mapOf(
                TimeSlot("Morning", 8) to Dosage(2),
                TimeSlot("Evening", 20) to Dosage(1)
            )
        )

        // When
        val saved = medicationRepository.save(medication)

        // Then
        assertThat(saved).isEqualTo(medication)

        // Verify round-trip
        val loaded = medicationRepository.findById(medication.id)
        assertThat(loaded).isNotNull
        assertThat(loaded!!.id).isEqualTo(medication.id)
        assertThat(loaded.userId).isEqualTo(userId)
        assertThat(loaded.name).isEqualTo("Aspirin")
        assertThat(loaded.stock).isEqualTo(100)
        assertThat(loaded.dosageSchedule).hasSize(2)
        assertThat(loaded.dosageSchedule[TimeSlot("Morning", 8)]).isEqualTo(Dosage(2))
        assertThat(loaded.dosageSchedule[TimeSlot("Evening", 20)]).isEqualTo(Dosage(1))
    }

    @Test
    fun `should find all medications for specific user`() {
        // Given
        val userId1 = UserId.random()
        val userId2 = UserId.random()

        val med1 = Medication(
            id = MedicationId.random(),
            userId = userId1,
            name = "Aspirin",
            stock = 100,
            dosageSchedule = mapOf(TimeSlot("Morning", 8) to Dosage(2))
        )

        val med2 = Medication(
            id = MedicationId.random(),
            userId = userId1,
            name = "Ibuprofen",
            stock = 50,
            dosageSchedule = mapOf(TimeSlot("Evening", 20) to Dosage(1))
        )

        val med3 = Medication(
            id = MedicationId.random(),
            userId = userId2,
            name = "Paracetamol",
            stock = 75,
            dosageSchedule = mapOf(TimeSlot("Noon", 12) to Dosage(1))
        )

        medicationRepository.save(med1)
        medicationRepository.save(med2)
        medicationRepository.save(med3)

        // When
        val user1Medications = medicationRepository.findAllByUserId(userId1)
        val user2Medications = medicationRepository.findAllByUserId(userId2)

        // Then
        assertThat(user1Medications).hasSize(2)
        assertThat(user1Medications.map { it.name }).containsExactlyInAnyOrder("Aspirin", "Ibuprofen")

        assertThat(user2Medications).hasSize(1)
        assertThat(user2Medications[0].name).isEqualTo("Paracetamol")
    }

    @Test
    fun `should update existing medication`() {
        // Given
        val userId = UserId.random()
        val originalMedication = Medication(
            id = MedicationId.random(),
            userId = userId,
            name = "Aspirin",
            stock = 100,
            dosageSchedule = mapOf(TimeSlot("Morning", 8) to Dosage(2))
        )

        medicationRepository.save(originalMedication)

        // When - update stock
        val updatedMedication = originalMedication.decreaseStock(10)
        medicationRepository.save(updatedMedication)

        // Then
        val loaded = medicationRepository.findById(originalMedication.id)
        assertThat(loaded).isNotNull
        assertThat(loaded!!.stock).isEqualTo(90)
        assertThat(loaded.name).isEqualTo("Aspirin")
    }

    @Test
    fun `should return null for non-existent medication`() {
        // Given
        val nonExistentId = MedicationId.random()

        // When
        val result = medicationRepository.findById(nonExistentId)

        // Then
        assertThat(result).isNull()
    }

    @Test
    fun `should handle medications with empty dosage schedule`() {
        // Given
        val userId = UserId.random()
        val medication = Medication(
            id = MedicationId.random(),
            userId = userId,
            name = "Vitamin C",
            stock = 200,
            dosageSchedule = emptyMap()
        )

        // When
        medicationRepository.save(medication)

        // Then
        val loaded = medicationRepository.findById(medication.id)
        assertThat(loaded).isNotNull
        assertThat(loaded!!.dosageSchedule).isEmpty()
    }

    @Test
    fun `should map domain entity to JPA entity correctly`() {
        // Given
        val userId = UserId.random()
        val medication = Medication(
            id = MedicationId.random(),
            userId = userId,
            name = "Test Med",
            stock = 50,
            dosageSchedule = mapOf(
                TimeSlot("Morning", 8) to Dosage(1),
                TimeSlot("Evening", 20) to Dosage(2)
            )
        )

        // When
        medicationRepository.save(medication)

        // Then - verify entity was created in database
        val entities = springDataRepository.findAll()
        assertThat(entities).hasSize(1)

        val entity = entities[0]
        assertThat(entity.id).isEqualTo(medication.id.value)
        assertThat(entity.userId).isEqualTo(userId.value)
        assertThat(entity.name).isEqualTo("Test Med")
        assertThat(entity.stock).isEqualTo(50)
    }
}
