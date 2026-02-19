package info.adamdziedzic.pillstack.infrastructure.adapter.web

import com.fasterxml.jackson.annotation.JsonInclude
import info.adamdziedzic.pillstack.domain.model.AuditLogEntry

@JsonInclude(JsonInclude.Include.NON_NULL)
data class AuditLogResponse(
    val id: String,
    val eventType: String,
    val description: String,
    val timestamp: String,
    val slotName: String?
) {
    companion object {
        fun fromDomain(entry: AuditLogEntry): AuditLogResponse {
            return AuditLogResponse(
                id = entry.id.value.toString(),
                eventType = entry.eventType.name,
                description = entry.description,
                timestamp = entry.timestamp.toString(),
                slotName = entry.slotName
            )
        }
    }
}
