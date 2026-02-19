package info.adamdziedzic.pillstack.domain.port.out

import info.adamdziedzic.pillstack.domain.model.AuditLogEntry
import info.adamdziedzic.pillstack.domain.model.UserId

interface AuditLogRepository {
    fun save(entry: AuditLogEntry): AuditLogEntry
    fun findAllByUserId(userId: UserId): List<AuditLogEntry>
}
