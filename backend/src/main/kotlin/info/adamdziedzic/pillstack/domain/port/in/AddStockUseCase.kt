package info.adamdziedzic.pillstack.domain.port.`in`

import info.adamdziedzic.pillstack.domain.model.Medication

/**
 * Input port (use case interface) for adding stock to medications.
 * This defines the application's public API for stock replenishment.
 */
interface AddStockUseCase {

    /**
     * Adds stock to an existing medication.
     *
     * @param command The command containing medication ID and amount to add
     * @return The updated medication with increased stock
     * @throws IllegalArgumentException if medication not found or amount is negative
     */
    fun addStock(command: AddStockCommand): Medication
}
