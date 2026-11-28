package info.adamdziedzic.pillstack.infrastructure.configuration

import info.adamdziedzic.pillstack.domain.port.`in`.SendDoseReminderUseCase
import org.slf4j.LoggerFactory
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component

@Component
class DoseReminderScheduler(
    private val sendDoseReminderUseCase: SendDoseReminderUseCase
) {

    private val log = LoggerFactory.getLogger(DoseReminderScheduler::class.java)

    @Scheduled(cron = "\${pillstack.schedule.morning:0 0 8 * * *}", zone = "Europe/Warsaw")
    fun sendMorningReminders() {
        log.info("Triggering Morning dose reminders")
        sendDoseReminderUseCase.sendRemindersForSlot("Morning")
    }

    @Scheduled(cron = "\${pillstack.schedule.evening:0 0 20 * * *}", zone = "Europe/Warsaw")
    fun sendEveningReminders() {
        log.info("Triggering Evening dose reminders")
        sendDoseReminderUseCase.sendRemindersForSlot("Evening")
    }
}
