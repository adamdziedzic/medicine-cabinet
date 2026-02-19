package info.adamdziedzic.pillstack.infrastructure.adapter.persistence

import jakarta.persistence.*
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "audit_log_entries")
class AuditLogEntity(
    @Id
    var id: UUID,

    @Column(nullable = false)
    var userId: UUID,

    @Column(nullable = false)
    var eventType: String,

    @Column(nullable = false)
    var description: String,

    @Column(nullable = false)
    var timestamp: Instant,

    @Column(nullable = true)
    var slotName: String?
) {
    protected constructor() : this(UUID.randomUUID(), UUID.randomUUID(), "", "", Instant.EPOCH, null)
}
