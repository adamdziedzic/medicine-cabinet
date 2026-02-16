package info.adamdziedzic.pillstack.domain.model

import java.time.LocalTime

data class TimeSlotConfiguration(
    val userId: UserId,
    val morningTime: LocalTime,
    val eveningTime: LocalTime
)
