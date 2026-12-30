package info.adamdziedzic.pillstack.domain.model

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.assertThrows

class MedicationTest {

    private val testId = MedicationId.random()
    private val testUserId = UserId.random()

    @Test
    fun `should initialize with stock`() {
        // given
        val name = "Aspirin"
        val initialStock = 30

        // when
        val medication = Medication(testId, testUserId, name, initialStock)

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
            Medication(testId, testUserId, name, negativeStock)
        }
    }

    @Test
    fun `should require non-blank name`() {
        // given
        val blankName = ""
        val stock = 30

        // when & then
        assertThrows<IllegalArgumentException> {
            Medication(testId, testUserId, blankName, stock)
        }
    }

    @Test
    fun `should reduce stock when taking dose`() {
        // given
        val medication = Medication(testId, testUserId, "Aspirin", 30)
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
        val medication = Medication(testId, testUserId, "Aspirin", 5)
        val excessiveDose = 10

        // when & then
        assertThrows<IllegalArgumentException> {
            medication.decreaseStock(excessiveDose)
        }
    }

    @Test
    fun `should allow decreasing stock to zero`() {
        // given
        val medication = Medication(testId, testUserId, "Aspirin", 5)

        // when
        val updatedMedication = medication.decreaseStock(5)

        // then
        assertEquals(0, updatedMedication.stock)
    }

    @Test
    fun `should store dosage per slot name`() {
        val schedule = mapOf("Morning" to Dosage(1), "Evening" to Dosage(2))

        val medication = Medication(testId, testUserId, "Aspirin", 30, schedule)

        assertEquals(2, medication.dosageSchedule.size)
        assertEquals(Dosage(1), medication.dosageSchedule["Morning"])
        assertEquals(Dosage(2), medication.dosageSchedule["Evening"])
    }

    @Test
    fun `should allow medication without dosage schedule`() {
        // given & when
        val medication = Medication(testId, testUserId, "Aspirin", 30)

        // then
        assertTrue(medication.dosageSchedule.isEmpty())
    }

    @Test
    fun `should calculate daily consumption from dosage schedule`() {
        val schedule = mapOf("Morning" to Dosage(1), "Noon" to Dosage(2), "Evening" to Dosage(1))
        val medication = Medication(testId, testUserId, "Aspirin", 30, schedule)

        val dailyConsumption = medication.calculateDailyConsumption()

        assertEquals(4, dailyConsumption)
    }

    @Test
    fun `should return zero daily consumption for empty schedule`() {
        // given
        val medication = Medication(testId, testUserId, "Aspirin", 30)

        // when
        val dailyConsumption = medication.calculateDailyConsumption()

        // then
        assertEquals(0, dailyConsumption)
    }

    @Test
    fun `should increase stock by specified amount`() {
        // given
        val medication = Medication(testId, testUserId, "Aspirin", 30)
        val addAmount = 20

        // when
        val updatedMedication = medication.increaseStock(addAmount)

        // then
        assertEquals(50, updatedMedication.stock)
        assertEquals("Aspirin", updatedMedication.name)
        // Original should remain unchanged (immutability)
        assertEquals(30, medication.stock)
    }

    @Test
    fun `should reject negative increase amount`() {
        // given
        val medication = Medication(testId, testUserId, "Aspirin", 30)
        val negativeAmount = -5

        // when & then
        assertThrows<IllegalArgumentException> {
            medication.increaseStock(negativeAmount)
        }
    }

    @Test
    fun `should allow increasing stock by zero`() {
        // given
        val medication = Medication(testId, testUserId, "Aspirin", 30)

        // when
        val updatedMedication = medication.increaseStock(0)

        // then
        assertEquals(30, updatedMedication.stock)
    }

    @Test
    fun `should calculate days remaining based on stock and daily consumption`() {
        val schedule = mapOf("Morning" to Dosage(2), "Evening" to Dosage(1))
        val medication = Medication(testId, testUserId, "Aspirin", 42, schedule)

        val daysRemaining = medication.calculateDaysRemaining()

        assertEquals(14, daysRemaining)
    }

    @Test
    fun `should return max int days remaining when no dosage schedule`() {
        val medication = Medication(testId, testUserId, "Aspirin", 30)

        val daysRemaining = medication.calculateDaysRemaining()

        assertEquals(Int.MAX_VALUE, daysRemaining)
    }

    @Test
    fun `should return zero days remaining when stock is zero`() {
        val schedule = mapOf("Morning" to Dosage(1))
        val medication = Medication(testId, testUserId, "Aspirin", 0, schedule)

        val daysRemaining = medication.calculateDaysRemaining()

        assertEquals(0, daysRemaining)
    }

    @Test
    fun `should store dose and package size`() {
        val medication = Medication(testId, testUserId, "Aspirin", 30, dose = "500 mg", packageSize = 30)

        assertEquals("500 mg", medication.dose)
        assertEquals(30, medication.packageSize)
    }

    @Test
    fun `should reject non-positive package size`() {
        assertThrows<IllegalArgumentException> {
            Medication(testId, testUserId, "Aspirin", 30, packageSize = 0)
        }
    }
}
