package info.adamdziedzic.pillstack.infrastructure.adapter.persistence

import info.adamdziedzic.pillstack.domain.model.*
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import org.springframework.context.annotation.Import
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.context.ContextConfiguration

@DataJpaTest
@ActiveProfiles("test")
@ContextConfiguration(classes = [info.adamdziedzic.pillstack.PillStackTestApplication::class])
@Import(MedicationPersistenceAdapter::class)
class MedicationPersistenceAdapterTest {

    @Autowired
    private lateinit var medicationRepository: MedicationPersistenceAdapter

    @Autowired
    private lateinit var springDataRepository: SpringDataMedicationRepository

    private fun aMedication(
        userId: UserId = UserId.random(),
        name: String = "Aspirin",
        stock: Int = 100,
        schedule: Map<TimeSlot, Dosage> = mapOf(TimeSlot("Morning", 8) to Dosage(2))
    ) = Medication(MedicationId.random(), userId, name, stock, schedule)

    private fun morningSlot() = TimeSlot("Morning", 8)
    private fun eveningSlot() = TimeSlot("Evening", 20)

    private fun MedicationPersistenceAdapter.saveAndReload(medication: Medication): Medication? {
        save(medication)
        return findById(medication.id)
    }

    private fun MedicationPersistenceAdapter.saveAll(vararg medications: Medication) {
        medications.forEach { save(it) }
    }

    private fun medications(vararg names: String, userId: UserId) =
        names.map { aMedication(userId = userId, name = it) }

    @Test
    fun `should save and load medication with full round-trip`() {
        val medication = aMedication(schedule = mapOf(morningSlot() to Dosage(2), eveningSlot() to Dosage(1)))

        val loaded = medicationRepository.saveAndReload(medication)

        assertThat(loaded).isEqualTo(medication)
        assertThat(loaded!!.dosageSchedule).hasSize(2)
        assertThat(loaded.dosageSchedule[morningSlot()]).isEqualTo(Dosage(2))
        assertThat(loaded.dosageSchedule[eveningSlot()]).isEqualTo(Dosage(1))
    }

    @Test
    fun `should find all medications for specific user`() {
        val user1 = UserId.random()
        val user2 = UserId.random()
        medicationRepository.saveAll(*medications("Aspirin", "Ibuprofen", userId = user1).toTypedArray())
        medicationRepository.saveAll(*medications("Paracetamol", userId = user2).toTypedArray())
        val user1Meds = medicationRepository.findAllByUserId(user1)
        val user2Meds = medicationRepository.findAllByUserId(user2)
        assertThat(user1Meds.map { it.name }).containsExactlyInAnyOrder("Aspirin", "Ibuprofen")
        assertThat(user2Meds).hasSize(1).first().extracting { it.name }.isEqualTo("Paracetamol")
    }

    @Test
    fun `should update existing medication`() {
        val original = aMedication(stock = 100)
        medicationRepository.save(original)

        medicationRepository.save(original.decreaseStock(10))

        val loaded = medicationRepository.findById(original.id)
        assertThat(loaded?.stock).isEqualTo(90)
        assertThat(loaded?.name).isEqualTo("Aspirin")
    }

    @Test
    fun `should return null for non-existent medication`() {
        val nonExistentId = MedicationId.random()

        val result = medicationRepository.findById(nonExistentId)

        assertThat(result).isNull()
    }

    @Test
    fun `should handle medications with empty dosage schedule`() {
        val medication = aMedication(schedule = emptyMap())

        val loaded = medicationRepository.saveAndReload(medication)

        assertThat(loaded?.dosageSchedule).isEmpty()
    }

    @Test
    fun `should map domain entity to JPA entity correctly`() {
        val medication = aMedication(name = "Test Med", stock = 50, schedule = mapOf(morningSlot() to Dosage(1), eveningSlot() to Dosage(2)))
        medicationRepository.save(medication)
        val entity = springDataRepository.findAll().first()
        assertThat(entity.id).isEqualTo(medication.id.value)
        assertThat(entity.userId).isEqualTo(medication.userId.value)
        assertThat(entity.name).isEqualTo("Test Med")
        assertThat(entity.stock).isEqualTo(50)
    }
}
