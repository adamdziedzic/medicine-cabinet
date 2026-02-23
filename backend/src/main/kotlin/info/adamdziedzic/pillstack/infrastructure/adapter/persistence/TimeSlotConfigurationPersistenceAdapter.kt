package info.adamdziedzic.pillstack.infrastructure.adapter.persistence

import info.adamdziedzic.pillstack.domain.model.TimeSlotConfiguration
import info.adamdziedzic.pillstack.domain.model.UserId
import info.adamdziedzic.pillstack.domain.port.out.TimeSlotConfigurationRepository
import org.springframework.stereotype.Component

@Component
class TimeSlotConfigurationPersistenceAdapter(
    private val repository: SpringDataTimeSlotConfigurationRepository
) : TimeSlotConfigurationRepository {

    override fun save(configuration: TimeSlotConfiguration): TimeSlotConfiguration {
        val saved = repository.save(configuration.toEntity())
        return saved.toDomain()
    }

    override fun findByUserId(userId: UserId): TimeSlotConfiguration? {
        return repository.findById(userId.value)
            .map { it.toDomain() }
            .orElse(null)
    }

    override fun findAll(): List<TimeSlotConfiguration> {
        return repository.findAll().map { it.toDomain() }
    }
}
