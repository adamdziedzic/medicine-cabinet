package info.adamdziedzic.pillstack.infrastructure.configuration

import info.adamdziedzic.pillstack.domain.port.`in`.CreateMedicationUseCase
import info.adamdziedzic.pillstack.domain.port.`in`.ListMedicationsUseCase
import info.adamdziedzic.pillstack.domain.port.out.MedicationRepository
import info.adamdziedzic.pillstack.domain.port.out.TimeSlotConfigurationRepository
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Profile

@Configuration
@Profile("!prod")
@ConditionalOnBean(MedicationRepository::class)
class PillStackDataSeederConfiguration {

    @Bean
    fun pillStackDataSeeder(
        createMedicationUseCase: CreateMedicationUseCase,
        listMedicationsUseCase: ListMedicationsUseCase,
        timeSlotConfigurationRepository: TimeSlotConfigurationRepository
    ): PillStackDataSeeder {
        return PillStackDataSeeder(createMedicationUseCase, listMedicationsUseCase, timeSlotConfigurationRepository)
    }
}
