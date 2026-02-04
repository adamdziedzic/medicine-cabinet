package info.adamdziedzic.pillstack.infrastructure.adapter.persistence

import info.adamdziedzic.pillstack.domain.model.Medication
import info.adamdziedzic.pillstack.domain.model.MedicationId
import info.adamdziedzic.pillstack.domain.model.UserId
import info.adamdziedzic.pillstack.domain.port.out.MedicationRepository
import org.springframework.stereotype.Component

/**
 * Adapter that implements the MedicationRepository port using Spring Data JPA.
 * This adapter translates between domain models and JPA entities.
 */
@Component
class MedicationPersistenceAdapter(
    private val springDataRepository: SpringDataMedicationRepository
) : MedicationRepository {

    override fun save(medication: Medication): Medication {
        val entity = medication.toEntity()
        val savedEntity = springDataRepository.save(entity)
        return savedEntity.toDomain()
    }

    override fun findById(id: MedicationId): Medication? {
        return springDataRepository.findById(id.value)
            .map { it.toDomain() }
            .orElse(null)
    }

    override fun findAllByUserId(userId: UserId): List<Medication> {
        return springDataRepository.findAllByUserId(userId.value)
            .map { it.toDomain() }
    }

    override fun findAll(): List<Medication> {
        return springDataRepository.findAll()
            .map { it.toDomain() }
    }
}
