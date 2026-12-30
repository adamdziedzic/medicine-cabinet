package info.adamdziedzic.pillstack.application

import info.adamdziedzic.pillstack.domain.port.`in`.SendDoseReminderUseCase
import info.adamdziedzic.pillstack.domain.port.out.PushSubscriptionRepository
import info.adamdziedzic.pillstack.domain.port.out.SendNotificationPort
import info.adamdziedzic.pillstack.domain.port.out.TimeSlotConfigurationRepository
import org.slf4j.LoggerFactory

class DoseReminderService(
    private val timeSlotConfigurationRepository: TimeSlotConfigurationRepository,
    private val pushSubscriptionRepository: PushSubscriptionRepository,
    private val sendNotificationPort: SendNotificationPort
) : SendDoseReminderUseCase {

    private val log = LoggerFactory.getLogger(DoseReminderService::class.java)

    private fun displaySlotName(slotName: String) = when (slotName) {
        "Morning" -> "Rano"
        "Evening" -> "Wieczór"
        else -> slotName
    }

    override fun sendRemindersForSlot(slotName: String) {
        val configs = timeSlotConfigurationRepository.findAll()
        log.info("Sending {} slot reminders to {} users", slotName, configs.size)

        for (config in configs) {
            val subscriptions = pushSubscriptionRepository.findAllByUserId(config.userId)
            for (subscription in subscriptions) {
                try {
                    sendNotificationPort.send(
                        subscription,
                        "PillStack — ${displaySlotName(slotName)}",
                        "Czas na dawkę! Otwórz aplikację, aby potwierdzić.",
                        mapOf("slot" to slotName)
                    )
                } catch (e: Exception) {
                    log.error("Failed to send push to {} for user {}", subscription.endpoint, config.userId, e)
                }
            }
        }
    }
}
