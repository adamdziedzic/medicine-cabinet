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
        var subscriptionCount = 0
        var sentCount = 0
        var failedCount = 0
        var usersWithoutSubscriptions = 0
        val failureTypes = mutableMapOf<String, Int>()

        for (config in configs) {
            val subscriptions = pushSubscriptionRepository.findAllByUserId(config.userId)
            subscriptionCount += subscriptions.size
            if (subscriptions.isEmpty()) usersWithoutSubscriptions++

            for (subscription in subscriptions) {
                try {
                    sendNotificationPort.send(
                        subscription,
                        "PillStack — ${displaySlotName(slotName)}",
                        "Czas na dawkę! Otwórz aplikację, aby potwierdzić.",
                        mapOf("slot" to slotName)
                    )
                    sentCount++
                } catch (e: Exception) {
                    failedCount++
                    failureTypes.merge(e.javaClass.simpleName, 1, Int::plus)
                }
            }
        }

        log.info(
            "{} reminder dispatch totals: users={} subscriptions={} sent={} failed={} usersWithoutSubscriptions={} failureTypes={}",
            slotName,
            configs.size,
            subscriptionCount,
            sentCount,
            failedCount,
            usersWithoutSubscriptions,
            failureTypes
        )
    }
}
