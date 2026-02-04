package info.adamdziedzic.pillstack.domain.port.`in`

import info.adamdziedzic.pillstack.domain.model.TimeSlot
import info.adamdziedzic.pillstack.domain.model.UserId

/**
 * Command for taking all medications scheduled for a specific time slot.
 *
 * @property userId The ID of the user taking the medications
 * @property timeSlot The time slot for which to take medications
 */
data class TakeDoseBatchCommand(
    val userId: UserId,
    val timeSlot: TimeSlot
)
