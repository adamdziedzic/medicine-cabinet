package info.adamdziedzic.pillstack.infrastructure.configuration

import info.adamdziedzic.pillstack.domain.port.out.TimeSlotConfigurationRepository
import info.adamdziedzic.pillstack.domain.port.out.UserRepository
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
@ConditionalOnBean(UserRepository::class)
class OwnerAccountConfiguration {

    @Bean
    fun ownerAccountInitializer(
        userRepository: UserRepository,
        timeSlotConfigurationRepository: TimeSlotConfigurationRepository,
        @Value("\${pillstack.owner.email}") ownerEmail: String
    ): OwnerAccountInitializer {
        return OwnerAccountInitializer(userRepository, timeSlotConfigurationRepository, ownerEmail)
    }
}
