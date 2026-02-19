package info.adamdziedzic.pillstack.application

import info.adamdziedzic.pillstack.domain.model.AuditLogEntry
import info.adamdziedzic.pillstack.domain.model.AuditLogEntryId
import info.adamdziedzic.pillstack.domain.model.UserId
import info.adamdziedzic.pillstack.domain.port.`in`.ListEventsUseCase
import info.adamdziedzic.pillstack.domain.port.`in`.RecordEventCommand
import info.adamdziedzic.pillstack.domain.port.`in`.RecordEventUseCase
import info.adamdziedzic.pillstack.domain.port.out.AuditLogRepository
import java.time.Instant

class AuditLogService(
    private val auditLogRepository: AuditLogRepository
) : RecordEventUseCase, ListEventsUseCase {

    override fun record(command: RecordEventCommand): AuditLogEntry {
        val entry = AuditLogEntry(
            id = AuditLogEntryId.random(),
            userId = command.userId,
            eventType = command.eventType,
            description = command.description,
            timestamp = Instant.now(),
            slotName = command.slotName
        )
        return auditLogRepository.save(entry)
    }

    override fun listEvents(userId: UserId): List<AuditLogEntry> {
        return auditLogRepository.findAllByUserId(userId).sortedByDescending { it.timestamp }
    }
}
