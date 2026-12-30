package info.adamdziedzic.pillstack.domain.port.`in`

import info.adamdziedzic.pillstack.domain.model.Dosage
import info.adamdziedzic.pillstack.domain.model.UserId

/**
 * Command for creating a new medication.
 *
 * @property userId The ID of the user creating the medication
 * @property name The name of the medication
 * @property stock Initial stock level
 * @property dosageSchedule Optional dosage schedule mapping slot names to dosages
 */
data class CreateMedicationCommand(
    val userId: UserId,
    val name: String,
    val stock: Int,
    val dosageSchedule: Map<String, Dosage> = emptyMap(),
    val dose: String? = null,
    val packageSize: Int? = null
)
