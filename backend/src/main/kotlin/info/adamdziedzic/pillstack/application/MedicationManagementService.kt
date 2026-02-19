package info.adamdziedzic.pillstack.application

import info.adamdziedzic.pillstack.domain.model.Medication
import info.adamdziedzic.pillstack.domain.model.MedicationId
import info.adamdziedzic.pillstack.domain.model.UserId
import info.adamdziedzic.pillstack.domain.port.`in`.AddStockCommand
import info.adamdziedzic.pillstack.domain.port.`in`.AddStockUseCase
import info.adamdziedzic.pillstack.domain.port.`in`.CreateMedicationCommand
import info.adamdziedzic.pillstack.domain.port.`in`.CreateMedicationUseCase
import info.adamdziedzic.pillstack.domain.port.`in`.ListMedicationsUseCase
import info.adamdziedzic.pillstack.domain.port.`in`.SkipDoseBatchCommand
import info.adamdziedzic.pillstack.domain.port.`in`.SkipDoseBatchUseCase
import info.adamdziedzic.pillstack.domain.port.`in`.TakeDoseBatchCommand
import info.adamdziedzic.pillstack.domain.port.`in`.TakeDoseBatchUseCase
import info.adamdziedzic.pillstack.domain.port.out.MedicationRepository

/**
 * Application service implementing medication-related use cases.
 * This service orchestrates domain logic and repository interactions.
 *
 * @property medicationRepository Repository for medication persistence
 */
class MedicationManagementService(
    private val medicationRepository: MedicationRepository
) : CreateMedicationUseCase, TakeDoseBatchUseCase, SkipDoseBatchUseCase, AddStockUseCase, ListMedicationsUseCase {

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

    override fun takeDoseBatch(command: TakeDoseBatchCommand): List<Medication> {
        val allMedications = medicationRepository.findAllByUserId(command.userId)
        
        // Map medications to (Medication, Dosage) pairs for those that have dosage for the time slot
        val medicationsWithDosage = allMedications.mapNotNull { medication ->
            medication.dosageSchedule[command.timeSlot]?.let { dosage ->
                medication to dosage
            }
        }
        
        // Filter out medications with insufficient stock — skip them instead of failing the batch
        val medicationsWithSufficientStock = medicationsWithDosage.filter { (medication, dosage) ->
            medication.stock >= dosage.quantity
        }
        
        // Decrease stock and save
        return medicationsWithSufficientStock.map { (medication, dosage) ->
            val updatedMedication = medication.decreaseStock(dosage.quantity)
            medicationRepository.save(updatedMedication)
        }
    }

    override fun addStock(command: AddStockCommand): Medication {
        val medication = medicationRepository.findById(command.medicationId)
            ?: throw IllegalArgumentException("Medication not found with ID: ${command.medicationId.value}")
        
        val updatedMedication = medication.increaseStock(command.amount)
        return medicationRepository.save(updatedMedication)
    }

    override fun listMedications(userId: UserId): List<Medication> {
        return medicationRepository.findAllByUserId(userId)
    }

    override fun skipDoseBatch(command: SkipDoseBatchCommand): List<Medication> {
        val allMedications = medicationRepository.findAllByUserId(command.userId)

        return allMedications.filter { medication ->
            medication.dosageSchedule.containsKey(command.timeSlot)
        }
    }
}
