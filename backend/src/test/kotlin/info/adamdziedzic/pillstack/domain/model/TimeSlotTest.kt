package info.adamdziedzic.pillstack.domain.model

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class TimeSlotTest {

    @Test
    fun `should create valid time slot with name and hour`() {
        // given
        val name = "Morning"
        val hour = 8

        // when
        val timeSlot = TimeSlot(name, hour)

        // then
        assertEquals(name, timeSlot.name)
        assertEquals(hour, timeSlot.hour)
    }

    @Test
    fun `should reject time slot with blank name`() {
        // given
        val blankName = ""
        val hour = 8

        // when & then
        assertThrows(IllegalArgumentException::class.java) {
            TimeSlot(blankName, hour)
        }
    }

    @Test
    fun `should reject time slot with negative hour`() {
        // given
        val name = "Morning"
        val invalidHour = -1

        // when & then
        assertThrows(IllegalArgumentException::class.java) {
            TimeSlot(name, invalidHour)
        }
    }

    @Test
    fun `should reject time slot with hour greater than 23`() {
        // given
        val name = "Evening"
        val invalidHour = 24

        // when & then
        assertThrows(IllegalArgumentException::class.java) {
            TimeSlot(name, invalidHour)
        }
    }

    @Test
    fun `should allow hour 0 (midnight)`() {
        // given
        val name = "Midnight"
        val hour = 0

        // when
        val timeSlot = TimeSlot(name, hour)

        // then
        assertEquals(0, timeSlot.hour)
    }

    @Test
    fun `should allow hour 23 (11 PM)`() {
        // given
        val name = "Late Night"
        val hour = 23

        // when
        val timeSlot = TimeSlot(name, hour)

        // then
        assertEquals(23, timeSlot.hour)
    }
}
