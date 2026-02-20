package info.adamdziedzic.pillstack.infrastructure.adapter.persistence

import jakarta.persistence.*
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "push_subscriptions")
class PushSubscriptionEntity(
    @Id
    var id: UUID,

    @Column(nullable = false)
    var userId: UUID,

    @Column(nullable = false, length = 2048)
    var endpoint: String,

    @Column(nullable = false, length = 512)
    var p256dh: String,

    @Column(nullable = false, length = 512)
    var auth: String,

    @Column(nullable = false)
    var createdAt: Instant
) {
    protected constructor() : this(UUID.randomUUID(), UUID.randomUUID(), "", "", "", Instant.EPOCH)
}
