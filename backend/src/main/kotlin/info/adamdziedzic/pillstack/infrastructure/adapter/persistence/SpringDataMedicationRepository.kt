package info.adamdziedzic.pillstack.infrastructure.adapter.persistence

import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

/**
 * Spring Data JPA repository for MedicationEntity.
 * Provides CRUD operations and custom queries.
 */
interface SpringDataMedicationRepository : JpaRepository<MedicationEntity, UUID> {
    /**
     * Finds all medications for a specific user.
     *
     * @param userId The user's ID
     * @return List of medication entities belonging to the user
     */
    fun findAllByUserId(userId: UUID): List<MedicationEntity>
}
