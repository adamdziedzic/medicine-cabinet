package info.adamdziedzic.pillstack.infrastructure.configuration

import info.adamdziedzic.pillstack.application.MedicationManagementService
import info.adamdziedzic.pillstack.domain.port.out.MedicationRepository
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class PillStackConfiguration {

    @Bean
    fun medicationManagementService(medicationRepository: MedicationRepository): MedicationManagementService {
        return MedicationManagementService(medicationRepository)
    }
}
