package info.adamdziedzic.pillstack.domain.model

/**
 * Domain model representing a medication with its current stock level and dosage schedule.
 * This is a pure domain object with no framework dependencies.
 *
 * @property id Unique identifier for the medication
 * @property userId Identifier of the user who owns this medication
 * @property name The name of the medication
 * @property stock Current stock level (number of pills available)
 * @property dosageSchedule Map of slot names to dosages defining how much to take per slot
 */
data class Medication(
    val id: MedicationId,
    val userId: UserId,
    val name: String,
    val stock: Int,
    val dosageSchedule: Map<String, Dosage> = emptyMap(),
    val dose: String? = null,
    val packageSize: Int? = null
) {

    init {
        require(name.isNotBlank()) { "Medication name cannot be blank" }
        require(stock >= 0) { "Medication stock cannot be negative" }
        require(packageSize == null || packageSize > 0) { "Package size must be positive" }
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

    /**
     * Calculates the total daily consumption based on the dosage schedule.
     * Sums up all dosage quantities from the schedule.
     *
     * @return total number of pills consumed per day
     */
    fun calculateDailyConsumption(): Int {
        return dosageSchedule.values.sumOf { it.quantity }
    }

    /**
     * Increases the stock by the specified amount and returns a new Medication instance.
     * This method preserves immutability by returning a new object.
     *
     * @param amount the amount to increase the stock by
     * @return new Medication instance with increased stock
     * @throws IllegalArgumentException if amount is negative
     */
    fun increaseStock(amount: Int): Medication {
        require(amount >= 0) { "Increase amount cannot be negative, but was: $amount" }
        val newStock = this.stock + amount
        return copy(stock = newStock)
    }

    /**
     * Calculates how many days the current stock will last based on the dosage schedule.
     * Uses integer division: stock / dailyConsumption.
     *
     * @return number of days remaining, or Int.MAX_VALUE if no dosage schedule is defined
     */
    fun calculateDaysRemaining(): Int {
        val dailyConsumption = calculateDailyConsumption()
        if (dailyConsumption == 0) return Int.MAX_VALUE
        return stock / dailyConsumption
    }
}
