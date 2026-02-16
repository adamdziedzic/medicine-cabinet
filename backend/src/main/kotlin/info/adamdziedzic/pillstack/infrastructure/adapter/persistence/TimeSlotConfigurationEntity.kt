package info.adamdziedzic.pillstack.infrastructure.adapter.persistence

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.LocalTime
import java.util.UUID

@Entity
@Table(name = "time_slot_configurations")
class TimeSlotConfigurationEntity(
    @Id
    var userId: UUID,

    @Column(nullable = false)
    var morningTime: LocalTime,

    @Column(nullable = false)
    var eveningTime: LocalTime
) {
    protected constructor() : this(UUID.randomUUID(), LocalTime.MIDNIGHT, LocalTime.MIDNIGHT)
}
