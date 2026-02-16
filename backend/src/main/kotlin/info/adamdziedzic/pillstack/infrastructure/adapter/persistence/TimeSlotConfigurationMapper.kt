package info.adamdziedzic.pillstack.infrastructure.adapter.persistence

import info.adamdziedzic.pillstack.domain.model.TimeSlotConfiguration
import info.adamdziedzic.pillstack.domain.model.UserId

fun TimeSlotConfiguration.toEntity(): TimeSlotConfigurationEntity {
    return TimeSlotConfigurationEntity(
        userId = userId.value,
        morningTime = morningTime,
        eveningTime = eveningTime
    )
}

fun TimeSlotConfigurationEntity.toDomain(): TimeSlotConfiguration {
    return TimeSlotConfiguration(
        userId = UserId(userId),
        morningTime = morningTime,
        eveningTime = eveningTime
    )
}
