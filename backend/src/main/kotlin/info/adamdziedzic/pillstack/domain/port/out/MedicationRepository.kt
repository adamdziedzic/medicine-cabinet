package info.adamdziedzic.pillstack.domain.port.out

import info.adamdziedzic.pillstack.domain.model.Medication
import info.adamdziedzic.pillstack.domain.model.MedicationId
import info.adamdziedzic.pillstack.domain.model.UserId

/**
 * Output port for medication persistence operations.
 * This interface defines the contract for medication repository implementations.
 * Implementations will be provided by the infrastructure layer (e.g., JPA adapter).
 */
interface MedicationRepository {

    /**
     * Persists a medication entity.
     *
     * @param medication The medication to save
     * @return The saved medication
     */
    fun save(medication: Medication): Medication

    /**
     * Finds a medication by its unique identifier.
     *
     * @param id The medication identifier
     * @return The medication if found, null otherwise
     */
    fun findById(id: MedicationId): Medication?

    /**
     * Retrieves all medications in the system.
     *
     * @return List of all medications
     */
    fun findAll(): List<Medication>

    /**
     * Retrieves all medications for a specific user.
     *
     * @param userId The user identifier
     * @return List of medications belonging to the user
     */
    fun findAllByUserId(userId: UserId): List<Medication>
}
