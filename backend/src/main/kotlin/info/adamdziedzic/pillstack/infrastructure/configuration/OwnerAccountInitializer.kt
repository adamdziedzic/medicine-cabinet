package info.adamdziedzic.pillstack.infrastructure.configuration

import info.adamdziedzic.pillstack.domain.model.AppUser
import info.adamdziedzic.pillstack.domain.model.TimeSlotConfiguration
import info.adamdziedzic.pillstack.domain.model.UserId
import info.adamdziedzic.pillstack.domain.port.out.TimeSlotConfigurationRepository
import info.adamdziedzic.pillstack.domain.port.out.UserRepository
import org.springframework.boot.ApplicationArguments
import org.springframework.boot.ApplicationRunner
import java.time.LocalTime
import java.util.UUID

class OwnerAccountInitializer(
    private val userRepository: UserRepository,
    private val timeSlotConfigurationRepository: TimeSlotConfigurationRepository,
    private val ownerEmail: String
) : ApplicationRunner {

    override fun run(args: ApplicationArguments) {
        val email = ownerEmail.trim()
        require(email.isNotBlank()) { "pillstack.owner.email must be configured" }

        val ownerId = UserId(UUID.fromString(PillStackDataSeeder.DEFAULT_USER_ID))
        val existingUsers = userRepository.findAll()
        val owner = userRepository.findByEmail(email)
            ?: existingUsers.firstOrNull { it.id == ownerId }
            ?: existingUsers.singleOrNull()
            ?: userRepository.save(AppUser(ownerId, email))

        if (owner.email != email) {
            userRepository.save(owner.copy(email = email))
        }

        val existingSlots = timeSlotConfigurationRepository.findByUserId(owner.id)
        if (existingSlots == null) {
            timeSlotConfigurationRepository.save(
                TimeSlotConfiguration(
                    userId = owner.id,
                    morningTime = LocalTime.of(9, 0),
                    eveningTime = LocalTime.of(21, 0)
                )
            )
        } else if (
            existingSlots.morningTime == LocalTime.of(8, 0) &&
            existingSlots.eveningTime == LocalTime.of(20, 0)
        ) {
            timeSlotConfigurationRepository.save(
                existingSlots.copy(
                    morningTime = LocalTime.of(9, 0),
                    eveningTime = LocalTime.of(21, 0)
                )
            )
        }
    }
}
