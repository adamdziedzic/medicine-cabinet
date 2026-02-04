package info.adamdziedzic.pillstack.domain.model

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.assertThrows

class MedicationTest {

    @Test
    fun `should initialize with stock`() {
        // given
        val name = "Aspirin"
        val initialStock = 30

        // when
        val medication = Medication(name, initialStock)

        // then
        assertEquals(name, medication.name)
        assertEquals(initialStock, medication.stock)
    }

    @Test
    fun `should require positive stock`() {
        // given
        val name = "Aspirin"
        val negativeStock = -5

        // when & then
        assertThrows<IllegalArgumentException> {
            Medication(name, negativeStock)
        }
    }

    @Test
    fun `should require non-blank name`() {
        // given
        val blankName = ""
        val stock = 30

        // when & then
        assertThrows<IllegalArgumentException> {
            Medication(blankName, stock)
        }
    }

    @Test
    fun `should reduce stock when taking dose`() {
        // given
        val medication = Medication("Aspirin", 30)
        val doseAmount = 2

        // when
        val updatedMedication = medication.decreaseStock(doseAmount)

        // then
        assertEquals(28, updatedMedication.stock)
        assertEquals("Aspirin", updatedMedication.name)
        // Original should remain unchanged (immutability)
        assertEquals(30, medication.stock)
    }

    @Test
    fun `should throw exception when stock would be negative`() {
        // given
        val medication = Medication("Aspirin", 5)
        val excessiveDose = 10

        // when & then
        assertThrows<IllegalArgumentException> {
            medication.decreaseStock(excessiveDose)
        }
    }

    @Test
    fun `should allow decreasing stock to zero`() {
        // given
        val medication = Medication("Aspirin", 5)

        // when
        val updatedMedication = medication.decreaseStock(5)

        // then
        assertEquals(0, updatedMedication.stock)
    }
}
