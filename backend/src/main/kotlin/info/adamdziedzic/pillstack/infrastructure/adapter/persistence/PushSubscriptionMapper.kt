package info.adamdziedzic.pillstack.infrastructure.adapter.persistence

import info.adamdziedzic.pillstack.domain.model.PushSubscription
import info.adamdziedzic.pillstack.domain.model.PushSubscriptionId
import info.adamdziedzic.pillstack.domain.model.UserId

fun PushSubscription.toEntity(): PushSubscriptionEntity {
    return PushSubscriptionEntity(
        id = this.id.value,
        userId = this.userId.value,
        endpoint = this.endpoint,
        p256dh = this.p256dh,
        auth = this.auth,
        createdAt = this.createdAt
    )
}

fun PushSubscriptionEntity.toDomain(): PushSubscription {
    return PushSubscription(
        id = PushSubscriptionId(this.id),
        userId = UserId(this.userId),
        endpoint = this.endpoint,
        p256dh = this.p256dh,
        auth = this.auth,
        createdAt = this.createdAt
    )
}
