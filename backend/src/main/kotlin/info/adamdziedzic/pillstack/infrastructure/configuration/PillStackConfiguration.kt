package info.adamdziedzic.pillstack.infrastructure.configuration

import info.adamdziedzic.pillstack.application.AuditLogService
import info.adamdziedzic.pillstack.application.DoseReminderService
import info.adamdziedzic.pillstack.application.LowStockAlertService
import info.adamdziedzic.pillstack.application.MagicLinkService
import info.adamdziedzic.pillstack.application.MedicationManagementService
import info.adamdziedzic.pillstack.application.PushSubscriptionService
import info.adamdziedzic.pillstack.domain.port.`in`.RecordEventUseCase
import info.adamdziedzic.pillstack.domain.port.out.AuditLogRepository
import info.adamdziedzic.pillstack.domain.port.out.MagicLinkTokenRepository
import info.adamdziedzic.pillstack.domain.port.out.MedicationRepository
import info.adamdziedzic.pillstack.domain.port.out.PushSubscriptionRepository
import info.adamdziedzic.pillstack.domain.port.out.SendEmailPort
import info.adamdziedzic.pillstack.domain.port.out.SendMagicLinkEmailPort
import info.adamdziedzic.pillstack.domain.port.out.SendNotificationPort
import info.adamdziedzic.pillstack.domain.port.out.TimeSlotConfigurationRepository
import info.adamdziedzic.pillstack.domain.port.out.UserRepository
import info.adamdziedzic.pillstack.infrastructure.adapter.email.MagicLinkEmailAdapter
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class PillStackConfiguration(
    @Value("\${pillstack.app.base-url}") private val appBaseUrl: String
) {

    @Bean
    fun auditLogService(
        auditLogRepository: AuditLogRepository
    ): AuditLogService {
        return AuditLogService(auditLogRepository)
    }

    @Bean
    fun medicationManagementService(
        medicationRepository: MedicationRepository,
        timeSlotConfigurationRepository: TimeSlotConfigurationRepository,
        recordEventUseCase: RecordEventUseCase
    ): MedicationManagementService {
        return MedicationManagementService(medicationRepository, timeSlotConfigurationRepository, recordEventUseCase)
    }

    @Bean
    fun pushSubscriptionService(
        pushSubscriptionRepository: PushSubscriptionRepository
    ): PushSubscriptionService {
        return PushSubscriptionService(pushSubscriptionRepository)
    }

    @Bean
    fun doseReminderService(
        timeSlotConfigurationRepository: TimeSlotConfigurationRepository,
        pushSubscriptionRepository: PushSubscriptionRepository,
        sendNotificationPort: SendNotificationPort
    ): DoseReminderService {
        return DoseReminderService(timeSlotConfigurationRepository, pushSubscriptionRepository, sendNotificationPort)
    }

    @Bean
    fun lowStockAlertService(
        medicationRepository: MedicationRepository,
        pushSubscriptionRepository: PushSubscriptionRepository,
        sendNotificationPort: SendNotificationPort,
        recordEventUseCase: RecordEventUseCase
    ): LowStockAlertService {
        return LowStockAlertService(medicationRepository, pushSubscriptionRepository, sendNotificationPort, recordEventUseCase)
    }

    @Bean
    fun magicLinkEmailAdapter(
        sendEmailPort: SendEmailPort
    ): SendMagicLinkEmailPort {
        return MagicLinkEmailAdapter(sendEmailPort)
    }

    @Bean
    fun magicLinkService(
        userRepository: UserRepository,
        magicLinkTokenRepository: MagicLinkTokenRepository,
        timeSlotConfigurationRepository: TimeSlotConfigurationRepository,
        sendMagicLinkEmailPort: SendMagicLinkEmailPort
    ): MagicLinkService {
        return MagicLinkService(
            userRepository,
            magicLinkTokenRepository,
            timeSlotConfigurationRepository,
            sendMagicLinkEmailPort,
            appBaseUrl
        )
    }
}
