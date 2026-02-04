package info.adamdziedzic.pillstack.domain.model

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.util.UUID

class MedicationIdTest {

    @Test
    fun `should create medication id with valid UUID`() {
        // given
        val uuid = UUID.randomUUID()

        // when
        val medicationId = MedicationId(uuid)

        // then
        assertEquals(uuid, medicationId.value)
    }

    @Test
    fun `should create medication id from string`() {
        // given
        val uuidString = "123e4567-e89b-12d3-a456-426614174000"

        // when
        val medicationId = MedicationId.fromString(uuidString)

        // then
        assertEquals(uuidString, medicationId.value.toString())
    }

    @Test
    fun `should generate random medication id`() {
        // when
        val id1 = MedicationId.random()
        val id2 = MedicationId.random()

        // then
        assertNotEquals(id1, id2)
    }

    @Test
    fun `should maintain equality based on UUID value`() {
        // given
        val uuid = UUID.randomUUID()
        val id1 = MedicationId(uuid)
        val id2 = MedicationId(uuid)

        // then
        assertEquals(id1, id2)
        assertEquals(id1.hashCode(), id2.hashCode())
    }
}
