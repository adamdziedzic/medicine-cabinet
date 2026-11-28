package info.adamdziedzic.pillstack.infrastructure.configuration

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.scheduling.annotation.Scheduled

class DoseReminderSchedulerTest {

    @Test
    fun `reminders use Warsaw timezone`() {
        listOf("sendMorningReminders", "sendEveningReminders").forEach { method ->
            val scheduled = DoseReminderScheduler::class.java
                .getDeclaredMethod(method)
                .getAnnotation(Scheduled::class.java)
            assertThat(scheduled.zone).isEqualTo("Europe/Warsaw")
        }
    }
}
