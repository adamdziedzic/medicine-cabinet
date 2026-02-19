package info.adamdziedzic.pillstack.domain.port.`in`

import info.adamdziedzic.pillstack.domain.model.AuditLogEntry

interface RecordEventUseCase {
    fun record(command: RecordEventCommand): AuditLogEntry
}
