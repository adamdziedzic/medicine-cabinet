package info.adamdziedzic.pillstack.domain.port.`in`

import info.adamdziedzic.pillstack.domain.model.Medication

/**
 * Input port (use case interface) for taking medications in batch for a time slot.
 * This defines the application's public API for batch dose taking.
 */
interface TakeDoseBatchUseCase {

    /**
     * Takes all medications scheduled for the specified time slot.
     * Decreases stock for each medication based on its dosage schedule.
     *
     * @param command The command containing user and time slot information
     * @return List of updated medications
     * @throws IllegalArgumentException if any medication has insufficient stock
     */
    fun takeDoseBatch(command: TakeDoseBatchCommand): List<Medication>
}
