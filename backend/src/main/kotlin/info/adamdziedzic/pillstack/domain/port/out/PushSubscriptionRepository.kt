package info.adamdziedzic.pillstack.domain.port.out

import info.adamdziedzic.pillstack.domain.model.PushSubscription
import info.adamdziedzic.pillstack.domain.model.UserId

interface PushSubscriptionRepository {
    fun save(subscription: PushSubscription): PushSubscription
    fun findAllByUserId(userId: UserId): List<PushSubscription>
    fun deleteByEndpoint(endpoint: String)
}
