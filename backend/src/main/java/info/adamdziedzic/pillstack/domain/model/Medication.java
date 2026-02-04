package info.adamdziedzic.pillstack.domain.model;

/**
 * Domain model representing a medication with its current stock level.
 * This is a pure domain object with no framework dependencies.
 */
public record Medication(String name, int stock) {

    public Medication {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Medication name cannot be blank");
        }
        if (stock < 0) {
            throw new IllegalArgumentException("Medication stock cannot be negative");
        }
    }

    /**
     * Decreases the stock by the specified amount and returns a new Medication instance.
     * This method preserves immutability by returning a new object.
     *
     * @param amount the amount to decrease from stock
     * @return new Medication instance with decreased stock
     * @throws IllegalArgumentException if the resulting stock would be negative
     */
    public Medication decreaseStock(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Decrease amount cannot be negative");
        }
        int newStock = this.stock - amount;
        if (newStock < 0) {
            throw new IllegalArgumentException(
                "Cannot decrease stock by " + amount + ". Current stock: " + this.stock
            );
        }
        return new Medication(this.name, newStock);
    }
}
