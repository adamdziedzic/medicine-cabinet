package info.adamdziedzic.pillstack.domain.port.`in`

import info.adamdziedzic.pillstack.domain.model.UserId

/**
 * Command for taking all medications scheduled for a specific slot.
 *
 * @property userId The ID of the user taking the medications
 * @property slotName The name of the slot for which to take medications (e.g. "Morning", "Evening")
 */
data class TakeDoseBatchCommand(
    val userId: UserId,
    val slotName: String
)
