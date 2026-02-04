package info.adamdziedzic.pillstack.domain.model

/**
 * Domain model representing a medication with its current stock level.
 * This is a pure domain object with no framework dependencies.
 */
data class Medication(val name: String, val stock: Int) {

    init {
        require(name.isNotBlank()) { "Medication name cannot be blank" }
        require(stock >= 0) { "Medication stock cannot be negative" }
    }

    /**
     * Decreases the stock by the specified amount and returns a new Medication instance.
     * This method preserves immutability by returning a new object.
     *
     * @param amount the amount to decrease from stock
     * @return new Medication instance with decreased stock
     * @throws IllegalArgumentException if the resulting stock would be negative
     */
    fun decreaseStock(amount: Int): Medication {
        require(amount >= 0) { "Decrease amount cannot be negative" }
        val newStock = this.stock - amount
        require(newStock >= 0) {
            "Cannot decrease stock by $amount. Current stock: ${this.stock}"
        }
        return copy(stock = newStock)
    }
}
