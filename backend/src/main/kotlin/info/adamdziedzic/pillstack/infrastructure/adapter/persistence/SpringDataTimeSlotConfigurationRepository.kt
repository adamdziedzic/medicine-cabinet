package info.adamdziedzic.pillstack.infrastructure.adapter.persistence

import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface SpringDataTimeSlotConfigurationRepository : JpaRepository<TimeSlotConfigurationEntity, UUID>
