package info.adamdziedzic.pillstack.domain.port.`in`

import info.adamdziedzic.pillstack.domain.model.EventType
import info.adamdziedzic.pillstack.domain.model.UserId

data class RecordEventCommand(
    val userId: UserId,
    val eventType: EventType,
    val description: String,
    val slotName: String? = null
)
