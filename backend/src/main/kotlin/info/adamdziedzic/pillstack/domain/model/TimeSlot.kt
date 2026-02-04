package info.adamdziedzic.pillstack.domain.model

/**
 * Value object representing a time slot in a day when medication should be taken.
 * Immutable and validated at construction.
 *
 * @property name The display name of the time slot (e.g., "Morning", "Evening")
 * @property hour The hour of the day (0-23) when the medication should be taken
 */
data class TimeSlot(val name: String, val hour: Int) {
    init {
        require(name.isNotBlank()) { "TimeSlot name cannot be blank" }
        require(hour in 0..23) { "TimeSlot hour must be between 0 and 23, but was: $hour" }
    }
}
