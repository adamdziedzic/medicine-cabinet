package info.adamdziedzic.pillstack.domain.port.`in`

import info.adamdziedzic.pillstack.domain.model.TimeSlot
import info.adamdziedzic.pillstack.domain.model.UserId

data class SkipDoseBatchCommand(
    val userId: UserId,
    val timeSlot: TimeSlot
)
