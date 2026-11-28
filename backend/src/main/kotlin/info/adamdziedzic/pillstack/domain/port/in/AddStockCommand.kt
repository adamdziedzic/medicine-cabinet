package info.adamdziedzic.pillstack.domain.port.`in`

import info.adamdziedzic.pillstack.domain.model.MedicationId
import info.adamdziedzic.pillstack.domain.model.UserId

/**
 * Command for adding stock to an existing medication.
 *
 * @property userId The ID of the user owning the medication
 * @property medicationId The ID of the medication to add stock to
 * @property amount The amount of stock to add (must be non-negative)
 */
data class AddStockCommand(
    val userId: UserId,
    val medicationId: MedicationId,
    val amount: Int
)
