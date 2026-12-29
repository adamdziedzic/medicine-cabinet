package info.adamdziedzic.pillstack.infrastructure.configuration

import info.adamdziedzic.pillstack.application.OwnerPasswordAuthenticator
import info.adamdziedzic.pillstack.domain.port.out.TimeSlotConfigurationRepository
import info.adamdziedzic.pillstack.domain.port.out.UserRepository
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder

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

    @Bean
    fun ownerPasswordAuthenticator(
        userRepository: UserRepository,
        @Value("\${pillstack.owner.password}") ownerPassword: String
    ): OwnerPasswordAuthenticator {
        val encoder = BCryptPasswordEncoder()
        return OwnerPasswordAuthenticator(userRepository, encoder, encoder.encode(ownerPassword.trim()))
    }
}
