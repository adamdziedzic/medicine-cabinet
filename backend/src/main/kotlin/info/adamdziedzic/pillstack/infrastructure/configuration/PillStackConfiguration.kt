package info.adamdziedzic.pillstack.infrastructure.configuration

import info.adamdziedzic.pillstack.application.AuditLogService
import info.adamdziedzic.pillstack.application.MedicationManagementService
import info.adamdziedzic.pillstack.domain.port.out.AuditLogRepository
import info.adamdziedzic.pillstack.domain.port.out.MedicationRepository
import info.adamdziedzic.pillstack.domain.port.out.TimeSlotConfigurationRepository
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class PillStackConfiguration {

    @Bean
    fun medicationManagementService(
        medicationRepository: MedicationRepository,
        timeSlotConfigurationRepository: TimeSlotConfigurationRepository
    ): MedicationManagementService {
        return MedicationManagementService(medicationRepository, timeSlotConfigurationRepository)
    }

    @Bean
    fun auditLogService(
        auditLogRepository: AuditLogRepository
    ): AuditLogService {
        return AuditLogService(auditLogRepository)
    }
}
