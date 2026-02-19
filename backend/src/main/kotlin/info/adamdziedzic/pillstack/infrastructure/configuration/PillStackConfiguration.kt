package info.adamdziedzic.pillstack.infrastructure.configuration

import info.adamdziedzic.pillstack.application.MedicationManagementService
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
}
