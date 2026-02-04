package info.adamdziedzic.pillstack.domain.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MedicationTest {

    @Test
    void shouldInitializeWithStock() {
        // given
        String name = "Aspirin";
        int initialStock = 30;

        // when
        Medication medication = new Medication(name, initialStock);

        // then
        assertEquals(name, medication.name());
        assertEquals(initialStock, medication.stock());
    }

    @Test
    void shouldRequirePositiveStock() {
        // given
        String name = "Aspirin";
        int negativeStock = -5;

        // when & then
        assertThrows(IllegalArgumentException.class, () -> {
            new Medication(name, negativeStock);
        });
    }

    @Test
    void shouldRequireNonBlankName() {
        // given
        String blankName = "";
        int stock = 30;

        // when & then
        assertThrows(IllegalArgumentException.class, () -> {
            new Medication(blankName, stock);
        });
    }

    @Test
    void shouldReduceStockWhenTakingDose() {
        // given
        Medication medication = new Medication("Aspirin", 30);
        int doseAmount = 2;

        // when
        Medication updatedMedication = medication.decreaseStock(doseAmount);

        // then
        assertEquals(28, updatedMedication.stock());
        assertEquals("Aspirin", updatedMedication.name());
        // Original should remain unchanged (immutability)
        assertEquals(30, medication.stock());
    }

    @Test
    void shouldThrowExceptionWhenStockWouldBeNegative() {
        // given
        Medication medication = new Medication("Aspirin", 5);
        int excessiveDose = 10;

        // when & then
        assertThrows(IllegalArgumentException.class, () -> {
            medication.decreaseStock(excessiveDose);
        });
    }

    @Test
    void shouldAllowDecreasingStockToZero() {
        // given
        Medication medication = new Medication("Aspirin", 5);

        // when
        Medication updatedMedication = medication.decreaseStock(5);

        // then
        assertEquals(0, updatedMedication.stock());
    }
}
