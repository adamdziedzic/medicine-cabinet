package info.adamdziedzic.pillstack.application

import info.adamdziedzic.pillstack.domain.model.Medication
import info.adamdziedzic.pillstack.domain.model.MedicationId
import info.adamdziedzic.pillstack.domain.port.`in`.CreateMedicationCommand
import info.adamdziedzic.pillstack.domain.port.`in`.CreateMedicationUseCase
import info.adamdziedzic.pillstack.domain.port.out.MedicationRepository

/**
 * Application service implementing medication-related use cases.
 * This service orchestrates domain logic and repository interactions.
 *
 * @property medicationRepository Repository for medication persistence
 */
class MedicationManagementService(
    private val medicationRepository: MedicationRepository
) : CreateMedicationUseCase {

    override fun createMedication(command: CreateMedicationCommand): Medication {
        val medication = Medication(
            id = MedicationId.random(),
            userId = command.userId,
            name = command.name,
            stock = command.stock,
            dosageSchedule = command.dosageSchedule
        )
        
        return medicationRepository.save(medication)
    }
}
