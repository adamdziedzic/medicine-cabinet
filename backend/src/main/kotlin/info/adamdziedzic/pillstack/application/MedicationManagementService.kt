package info.adamdziedzic.pillstack.application

import info.adamdziedzic.pillstack.domain.model.Medication
import info.adamdziedzic.pillstack.domain.model.MedicationId
import info.adamdziedzic.pillstack.domain.model.EventType
import info.adamdziedzic.pillstack.domain.model.TimeSlotConfiguration
import info.adamdziedzic.pillstack.domain.model.UserId
import info.adamdziedzic.pillstack.domain.port.`in`.AddStockCommand
import info.adamdziedzic.pillstack.domain.port.`in`.AddStockUseCase
import info.adamdziedzic.pillstack.domain.port.`in`.CreateMedicationCommand
import info.adamdziedzic.pillstack.domain.port.`in`.CreateMedicationUseCase
import info.adamdziedzic.pillstack.domain.port.`in`.GetSlotsUseCase
import info.adamdziedzic.pillstack.domain.port.`in`.ListMedicationsUseCase
import info.adamdziedzic.pillstack.domain.port.`in`.RecordEventCommand
import info.adamdziedzic.pillstack.domain.port.`in`.RecordEventUseCase
import info.adamdziedzic.pillstack.domain.port.`in`.SkipDoseBatchCommand
import info.adamdziedzic.pillstack.domain.port.`in`.SkipDoseBatchUseCase
import info.adamdziedzic.pillstack.domain.port.`in`.TakeDoseBatchCommand
import info.adamdziedzic.pillstack.domain.port.`in`.TakeDoseBatchUseCase
import info.adamdziedzic.pillstack.domain.port.`in`.UpdateMedicationCommand
import info.adamdziedzic.pillstack.domain.port.`in`.UpdateMedicationUseCase
import info.adamdziedzic.pillstack.domain.port.out.MedicationRepository
import info.adamdziedzic.pillstack.domain.port.out.TimeSlotConfigurationRepository

/**
 * Application service implementing medication-related use cases.
 *
 * @property medicationRepository Repository for medication persistence
 * @property timeSlotConfigurationRepository Repository for time slot configuration persistence
 */
class MedicationManagementService(
    private val medicationRepository: MedicationRepository,
    private val timeSlotConfigurationRepository: TimeSlotConfigurationRepository,
    private val recordEventUseCase: RecordEventUseCase
) : CreateMedicationUseCase, TakeDoseBatchUseCase, SkipDoseBatchUseCase, AddStockUseCase, ListMedicationsUseCase, GetSlotsUseCase, UpdateMedicationUseCase {

    override fun createMedication(command: CreateMedicationCommand): Medication {
        val existingMedications = medicationRepository.findAllByUserId(command.userId)
        if (existingMedications.any { it.name.equals(command.name, ignoreCase = true) }) {
            throw DuplicateMedicationNameException(command.name)
        }

        val medication = Medication(
            id = MedicationId.random(),
            userId = command.userId,
            name = command.name,
            stock = command.stock,
            dosageSchedule = command.dosageSchedule,
            dose = command.dose,
            packageSize = command.packageSize
        )
        
        val saved = medicationRepository.save(medication)

        recordEventUseCase.record(RecordEventCommand(
            userId = command.userId,
            eventType = EventType.CREATE,
            description = "Dodano lek ${saved.name} (zapas ${saved.stock} szt.)"
        ))

        return saved
    }

    override fun updateMedication(command: UpdateMedicationCommand): Medication {
        val existing = medicationRepository.findById(command.medicationId)
            ?: throw IllegalArgumentException("Medication not found with ID: ${command.medicationId.value}")

        if (existing.userId != command.userId) {
            throw IllegalArgumentException("Medication not found with ID: ${command.medicationId.value}")
        }

        val duplicate = medicationRepository.findAllByUserId(command.userId)
            .any { it.id != command.medicationId && it.name.equals(command.name, ignoreCase = true) }
        if (duplicate) {
            throw DuplicateMedicationNameException(command.name)
        }

        val updated = existing.copy(
            name = command.name,
            stock = command.stock,
            dosageSchedule = command.dosageSchedule,
            dose = command.dose,
            packageSize = command.packageSize
        )
        val saved = medicationRepository.save(updated)

        val description = if (saved.stock != existing.stock) {
            "Zmieniono lek ${saved.name}: zapas ${existing.stock} → ${saved.stock} szt."
        } else {
            "Zmieniono lek ${saved.name}"
        }
        recordEventUseCase.record(RecordEventCommand(
            userId = command.userId,
            eventType = EventType.EDIT,
            description = description
        ))

        return saved
    }

    override fun takeDoseBatch(command: TakeDoseBatchCommand): List<Medication> {
        val allMedications = medicationRepository.findAllByUserId(command.userId)
        
        val medicationsWithDosage = allMedications.mapNotNull { medication ->
            medication.dosageSchedule[command.slotName]?.let { dosage ->
                medication to dosage
            }
        }
        
        val medicationsWithSufficientStock = medicationsWithDosage.filter { (medication, dosage) ->
            medication.stock >= dosage.quantity
        }
        
        val results = medicationsWithSufficientStock.map { (medication, dosage) ->
            val updatedMedication = medication.decreaseStock(dosage.quantity)
            medicationRepository.save(updatedMedication)
        }

        if (results.isNotEmpty()) {
            recordEventUseCase.record(RecordEventCommand(
                userId = command.userId,
                eventType = EventType.TAKE,
                description = "Przyjęto leki w slocie ${command.slotName}: ${results.joinToString(", ") { it.name }}",
                slotName = command.slotName
            ))
        }

        return results
    }

    override fun addStock(command: AddStockCommand): Medication {
        val medication = medicationRepository.findById(command.medicationId)
            ?: throw IllegalArgumentException("Medication not found with ID: ${command.medicationId.value}")

        if (medication.userId != command.userId) {
            throw IllegalArgumentException("Medication not found with ID: ${command.medicationId.value}")
        }

        val updatedMedication = medication.increaseStock(command.amount)
        val saved = medicationRepository.save(updatedMedication)

        recordEventUseCase.record(RecordEventCommand(
            userId = medication.userId,
            eventType = EventType.PURCHASE,
            description = "Dodano ${command.amount} szt. leku ${medication.name}"
        ))

        return saved
    }

    override fun listMedications(userId: UserId): List<Medication> {
        return medicationRepository.findAllByUserId(userId)
    }

    override fun skipDoseBatch(command: SkipDoseBatchCommand): List<Medication> {
        val allMedications = medicationRepository.findAllByUserId(command.userId)

        val results = allMedications.filter { medication ->
            medication.dosageSchedule.containsKey(command.slotName)
        }

        if (results.isNotEmpty()) {
            recordEventUseCase.record(RecordEventCommand(
                userId = command.userId,
                eventType = EventType.SKIP,
                description = "Pominięto leki w slocie ${command.slotName}: ${results.joinToString(", ") { it.name }}",
                slotName = command.slotName
            ))
        }

        return results
    }

    override fun getSlots(userId: UserId): TimeSlotConfiguration? {
        return timeSlotConfigurationRepository.findByUserId(userId)
    }
}
