package info.adamdziedzic.pillstack.infrastructure.configuration

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.springframework.scheduling.annotation.Scheduled

class LowStockAlertSchedulerTest {

    @Test
    fun `should schedule daily low stock check at noon in Warsaw`() {
        val scheduled = LowStockAlertScheduler::class.java
            .getMethod("checkLowStock")
            .getAnnotation(Scheduled::class.java)

        assertEquals("\${pillstack.schedule.low-stock-check:0 0 12 * * *}", scheduled.cron)
        assertEquals("Europe/Warsaw", scheduled.zone)
    }
}
