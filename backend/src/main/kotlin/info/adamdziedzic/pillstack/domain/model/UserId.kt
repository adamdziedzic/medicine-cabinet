package info.adamdziedzic.pillstack.domain.model

import java.util.UUID

/**
 * Value object representing a unique identifier for a User.
 * Wraps a UUID to provide type safety and domain semantics.
 *
 * @property value The UUID value
 */
data class UserId(val value: UUID) {
    companion object {
        /**
         * Creates a UserId from a string representation of a UUID.
         *
         * @param uuidString String representation of UUID
         * @return UserId instance
         * @throws IllegalArgumentException if the string is not a valid UUID
         */
        fun fromString(uuidString: String): UserId {
            return UserId(UUID.fromString(uuidString))
        }

        /**
         * Generates a new random UserId.
         *
         * @return New UserId with random UUID
         */
        fun random(): UserId {
            return UserId(UUID.randomUUID())
        }
    }
}
