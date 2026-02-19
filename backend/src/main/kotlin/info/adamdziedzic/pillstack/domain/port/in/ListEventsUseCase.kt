package info.adamdziedzic.pillstack.domain.port.`in`

import info.adamdziedzic.pillstack.domain.model.AuditLogEntry
import info.adamdziedzic.pillstack.domain.model.UserId

interface ListEventsUseCase {
    fun listEvents(userId: UserId): List<AuditLogEntry>
}
