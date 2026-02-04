package info.adamdziedzic.pillstack.domain.port.`in`

import info.adamdziedzic.pillstack.domain.model.Medication

/**
 * Input port (use case interface) for creating medications.
 * This defines the application's public API for medication creation.
 */
interface CreateMedicationUseCase {

    /**
     * Creates a new medication based on the provided command.
     *
     * @param command The command containing medication creation data
     * @return The created medication with generated ID
     */
    fun createMedication(command: CreateMedicationCommand): Medication
}
