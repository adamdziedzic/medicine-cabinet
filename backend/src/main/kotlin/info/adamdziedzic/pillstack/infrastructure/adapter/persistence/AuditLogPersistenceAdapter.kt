package info.adamdziedzic.pillstack.infrastructure.adapter.persistence

import info.adamdziedzic.pillstack.domain.model.AuditLogEntry
import info.adamdziedzic.pillstack.domain.model.UserId
import info.adamdziedzic.pillstack.domain.port.out.AuditLogRepository
import org.springframework.stereotype.Component

@Component
class AuditLogPersistenceAdapter(
    private val springDataRepository: SpringDataAuditLogRepository
) : AuditLogRepository {

    override fun save(entry: AuditLogEntry): AuditLogEntry {
        val entity = entry.toEntity()
        val savedEntity = springDataRepository.save(entity)
        return savedEntity.toDomain()
    }

    override fun findAllByUserId(userId: UserId): List<AuditLogEntry> {
        return springDataRepository.findAllByUserId(userId.value)
            .map { it.toDomain() }
    }
}
