package info.adamdziedzic.pillstack.domain.model

import java.util.UUID

/**
 * Value object representing a unique identifier for a Medication.
 * Wraps a UUID to provide type safety and domain semantics.
 *
 * @property value The UUID value
 */
data class MedicationId(val value: UUID) {
    companion object {
        /**
         * Creates a MedicationId from a string representation of a UUID.
         *
         * @param uuidString String representation of UUID
         * @return MedicationId instance
         * @throws IllegalArgumentException if the string is not a valid UUID
         */
        fun fromString(uuidString: String): MedicationId {
            return MedicationId(UUID.fromString(uuidString))
        }

        /**
         * Generates a new random MedicationId.
         *
         * @return New MedicationId with random UUID
         */
        fun random(): MedicationId {
            return MedicationId(UUID.randomUUID())
        }
    }
}
