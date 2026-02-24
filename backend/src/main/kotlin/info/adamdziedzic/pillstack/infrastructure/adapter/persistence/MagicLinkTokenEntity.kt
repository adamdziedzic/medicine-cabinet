package info.adamdziedzic.pillstack.infrastructure.adapter.persistence

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "magic_link_tokens")
class MagicLinkTokenEntity(
    @Id
    var token: UUID,

    @Column(nullable = false)
    var userId: UUID,

    @Column(nullable = false)
    var expiresAt: Instant
) {
    protected constructor() : this(UUID.randomUUID(), UUID.randomUUID(), Instant.EPOCH)
}
