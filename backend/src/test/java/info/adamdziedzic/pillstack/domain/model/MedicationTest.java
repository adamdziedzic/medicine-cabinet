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
}
