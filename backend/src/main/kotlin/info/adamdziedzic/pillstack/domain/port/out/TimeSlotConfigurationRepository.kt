package info.adamdziedzic.pillstack.domain.port.out

import info.adamdziedzic.pillstack.domain.model.TimeSlotConfiguration
import info.adamdziedzic.pillstack.domain.model.UserId

interface TimeSlotConfigurationRepository {
    fun save(configuration: TimeSlotConfiguration): TimeSlotConfiguration
    fun findByUserId(userId: UserId): TimeSlotConfiguration?
    fun findAll(): List<TimeSlotConfiguration>
}
