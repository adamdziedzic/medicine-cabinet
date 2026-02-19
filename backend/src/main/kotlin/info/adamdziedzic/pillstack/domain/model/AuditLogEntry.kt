package info.adamdziedzic.pillstack.domain.model

import java.time.Instant

data class AuditLogEntry(
    val id: AuditLogEntryId,
    val userId: UserId,
    val eventType: EventType,
    val description: String,
    val timestamp: Instant,
    val slotName: String? = null
)
