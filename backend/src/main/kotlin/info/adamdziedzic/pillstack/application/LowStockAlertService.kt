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
        const val LOW_STOCK_THRESHOLD_DAYS = 60
        private const val MAX_MEDICATIONS_IN_NOTIFICATION = 3
    }

    override fun checkAndNotify() {
        val medications = medicationRepository.findAll()
        log.info("Checking low stock for {} medications", medications.size)

        val lowStockByUser = medications
            .filter { it.calculateDailyConsumption() > 0 }
            .map { it to it.calculateDaysRemaining() }
            .filter { (_, daysRemaining) -> daysRemaining <= LOW_STOCK_THRESHOLD_DAYS }
            .groupBy { (medication, _) -> medication.userId }

        for ((userId, medicationDays) in lowStockByUser) {
            val sortedMedicationDays = medicationDays.sortedBy { it.second }
            val subscriptions = pushSubscriptionRepository.findAllByUserId(userId)
            val title = "PillStack — Czas uzupełnić zapas leków"
            val listedMedications = sortedMedicationDays
                .take(MAX_MEDICATIONS_IN_NOTIFICATION)
                .joinToString("\n") { (medication, days) ->
                    "${medication.name} — $days ${formatDays(days)}"
                }
            val additionalCount = sortedMedicationDays.size - MAX_MEDICATIONS_IN_NOTIFICATION
            val body = if (additionalCount > 0) {
                "$listedMedications\ni $additionalCount innych leków"
            } else {
                listedMedications
            }

            for (subscription in subscriptions) {
                try {
                    sendNotificationPort.send(
                        subscription,
                        title,
                        body,
                        emptyMap()
                    )
                } catch (e: Exception) {
                    log.error(
                        "Failed to send low stock alert to {}",
                        subscription.endpoint, e
                    )
                }
            }

            recordEventUseCase.record(RecordEventCommand(
                userId = userId,
                eventType = EventType.NOTIFICATION,
                description = "Alert o uzupełnieniu zapasu: " +
                    sortedMedicationDays.joinToString(", ") { (medication, days) ->
                        "${medication.name} ($days ${formatDays(days)})"
                    }
            ))
        }
    }

    private fun formatDays(days: Int): String = if (days == 1) "dzień" else "dni"
}
