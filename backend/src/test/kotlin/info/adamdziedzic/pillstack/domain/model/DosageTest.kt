package info.adamdziedzic.pillstack.domain.model

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class DosageTest {

    @Test
    fun `should create dosage with positive quantity`() {
        // given
        val quantity = 2

        // when
        val dosage = Dosage(quantity)

        // then
        assertEquals(quantity, dosage.quantity)
    }

    @Test
    fun `should create dosage with quantity of 1`() {
        // given
        val quantity = 1

        // when
        val dosage = Dosage(quantity)

        // then
        assertEquals(1, dosage.quantity)
    }

    @Test
    fun `should reject dosage with zero quantity`() {
        // given
        val invalidQuantity = 0

        // when & then
        assertThrows(IllegalArgumentException::class.java) {
            Dosage(invalidQuantity)
        }
    }

    @Test
    fun `should reject dosage with negative quantity`() {
        // given
        val invalidQuantity = -1

        // when & then
        assertThrows(IllegalArgumentException::class.java) {
            Dosage(invalidQuantity)
        }
    }
}
