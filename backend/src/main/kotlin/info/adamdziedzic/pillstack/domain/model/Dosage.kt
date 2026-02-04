package info.adamdziedzic.pillstack.domain.model

/**
 * Value object representing the quantity of medication to be taken at a specific time.
 * Immutable and validated at construction.
 *
 * @property quantity The number of pills/tablets to take (must be positive)
 */
data class Dosage(val quantity: Int) {
    init {
        require(quantity > 0) { "Dosage quantity must be positive, but was: $quantity" }
    }
}
