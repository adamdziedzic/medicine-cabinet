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
}
