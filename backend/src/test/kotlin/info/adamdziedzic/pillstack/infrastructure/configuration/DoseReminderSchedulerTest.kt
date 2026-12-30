package info.adamdziedzic.pillstack.infrastructure.configuration

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.scheduling.annotation.Scheduled

class DoseReminderSchedulerTest {

    @Test
    fun `morning reminders run at nine in Warsaw timezone`() {
        val scheduled = DoseReminderScheduler::class.java
            .getDeclaredMethod("sendMorningReminders")
            .getAnnotation(Scheduled::class.java)
        assertThat(scheduled.cron).isEqualTo("\${pillstack.schedule.morning:0 0 9 * * *}")
        assertThat(scheduled.zone).isEqualTo("Europe/Warsaw")
    }

    @Test
    fun `evening reminders run at twenty one in Warsaw timezone`() {
        val scheduled = DoseReminderScheduler::class.java
            .getDeclaredMethod("sendEveningReminders")
            .getAnnotation(Scheduled::class.java)
        assertThat(scheduled.cron).isEqualTo("\${pillstack.schedule.evening:0 0 21 * * *}")
        assertThat(scheduled.zone).isEqualTo("Europe/Warsaw")
    }
}
