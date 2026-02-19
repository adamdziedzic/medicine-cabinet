package info.adamdziedzic.pillstack.domain.model

import java.util.UUID

data class AuditLogEntryId(val value: UUID) {
    companion object {
        fun random(): AuditLogEntryId = AuditLogEntryId(UUID.randomUUID())
        fun fromString(uuidString: String): AuditLogEntryId = AuditLogEntryId(UUID.fromString(uuidString))
    }
}
