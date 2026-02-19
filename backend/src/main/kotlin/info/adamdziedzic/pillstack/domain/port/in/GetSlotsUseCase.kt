package info.adamdziedzic.pillstack.domain.port.`in`

import info.adamdziedzic.pillstack.domain.model.TimeSlotConfiguration
import info.adamdziedzic.pillstack.domain.model.UserId

interface GetSlotsUseCase {
    fun getSlots(userId: UserId): TimeSlotConfiguration?
}
