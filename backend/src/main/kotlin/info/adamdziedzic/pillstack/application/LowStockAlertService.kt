package info.adamdziedzic.pillstack.application

import info.adamdziedzic.pillstack.domain.model.EventType
import info.adamdziedzic.pillstack.domain.port.`in`.CheckLowStockUseCase
import info.adamdziedzic.pillstack.domain.port.`in`.RecordEventCommand
import info.adamdziedzic.pillstack.domain.port.`in`.RecordEventUseCase
import info.adamdziedzic.pillstack.domain.port.out.MedicationRepository
import info.adamdziedzic.pillstack.domain.port.out.PushSubscriptionRepository
import info.adamdziedzic.pillstack.domain.port.out.SendNotificationPort
import org.slf4j.LoggerFactory

class LowStockAlertService(
    private val medicationRepository: MedicationRepository,
    private val pushSubscriptionRepository: PushSubscriptionRepository,
    private val sendNotificationPort: SendNotificationPort,
    private val recordEventUseCase: RecordEventUseCase
) : CheckLowStockUseCase {

    private val log = LoggerFactory.getLogger(LowStockAlertService::class.java)

    companion object {
        const val LOW_STOCK_THRESHOLD_DAYS = 14
    }

    override fun checkAndNotify() {
        val medications = medicationRepository.findAll()
        log.info("Checking low stock for {} medications", medications.size)

        val lowStockMedications = medications.filter { it.calculateDaysRemaining() == LOW_STOCK_THRESHOLD_DAYS }

        for (medication in lowStockMedications) {
            val subscriptions = pushSubscriptionRepository.findAllByUserId(medication.userId)
            for (subscription in subscriptions) {
                try {
                    sendNotificationPort.send(
                        subscription,
                        "PillStack — Niski zapas",
                        "Lek ${medication.name} wystarczy na $LOW_STOCK_THRESHOLD_DAYS dni. Czas uzupełnić zapas!"
                    )
                } catch (e: Exception) {
                    log.error(
                        "Failed to send low stock alert for {} to {}",
                        medication.name, subscription.endpoint, e
                    )
                }
            }

            recordEventUseCase.record(RecordEventCommand(
                userId = medication.userId,
                eventType = EventType.NOTIFICATION,
                description = "Wysłano alert o niskim zapasie leku ${medication.name} (pozostało $LOW_STOCK_THRESHOLD_DAYS dni)"
            ))
        }
    }
}
