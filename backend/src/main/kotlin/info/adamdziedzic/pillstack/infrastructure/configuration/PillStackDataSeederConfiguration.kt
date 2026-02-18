package info.adamdziedzic.pillstack.infrastructure.configuration

import info.adamdziedzic.pillstack.domain.port.`in`.CreateMedicationUseCase
import info.adamdziedzic.pillstack.domain.port.`in`.ListMedicationsUseCase
import info.adamdziedzic.pillstack.domain.port.out.MedicationRepository
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
@ConditionalOnBean(MedicationRepository::class)
class PillStackDataSeederConfiguration {

    @Bean
    fun pillStackDataSeeder(
        createMedicationUseCase: CreateMedicationUseCase,
        listMedicationsUseCase: ListMedicationsUseCase
    ): PillStackDataSeeder {
        return PillStackDataSeeder(createMedicationUseCase, listMedicationsUseCase)
    }
}
