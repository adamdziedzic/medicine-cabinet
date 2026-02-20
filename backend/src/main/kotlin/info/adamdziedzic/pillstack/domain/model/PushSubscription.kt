package info.adamdziedzic.pillstack.domain.model

import java.time.Instant

data class PushSubscription(
    val id: PushSubscriptionId,
    val userId: UserId,
    val endpoint: String,
    val p256dh: String,
    val auth: String,
    val createdAt: Instant
)
