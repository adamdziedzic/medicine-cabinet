package info.adamdziedzic.pillstack.infrastructure.adapter.persistence

import jakarta.persistence.*
import java.util.UUID

/**
 * JPA entity representing a Medication in the database.
 * This is part of the infrastructure layer and should not be exposed to the domain.
 */
@Entity
@Table(name = "medications")
class MedicationEntity(
    @Id
    var id: UUID,

    @Column(nullable = false)
    var userId: UUID,

    @Column(nullable = false)
    var name: String,

    @Column(nullable = false)
    var stock: Int,

    /**
     * Stores the dosage schedule as JSON.
     * Format: [{"timeSlotName": "Morning", "timeSlotHour": 8, "dosageQuantity": 2}, ...]
     */
    @Column(nullable = false, columnDefinition = "TEXT")
    var dosageScheduleJson: String,

    @Column
    var dose: String? = null,

    @Column
    var packageSize: Int? = null
) {
    // JPA requires a no-arg constructor
    protected constructor() : this(UUID.randomUUID(), UUID.randomUUID(), "", 0, "[]", null, null)
}
