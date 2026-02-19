package info.adamdziedzic.pillstack.infrastructure.adapter.persistence

import info.adamdziedzic.pillstack.domain.model.AuditLogEntry
import info.adamdziedzic.pillstack.domain.model.AuditLogEntryId
import info.adamdziedzic.pillstack.domain.model.EventType
import info.adamdziedzic.pillstack.domain.model.UserId

fun AuditLogEntry.toEntity(): AuditLogEntity {
    return AuditLogEntity(
        id = this.id.value,
        userId = this.userId.value,
        eventType = this.eventType.name,
        description = this.description,
        timestamp = this.timestamp,
        slotName = this.slotName
    )
}

fun AuditLogEntity.toDomain(): AuditLogEntry {
    return AuditLogEntry(
        id = AuditLogEntryId(this.id),
        userId = UserId(this.userId),
        eventType = EventType.valueOf(this.eventType),
        description = this.description,
        timestamp = this.timestamp,
        slotName = this.slotName
    )
}
