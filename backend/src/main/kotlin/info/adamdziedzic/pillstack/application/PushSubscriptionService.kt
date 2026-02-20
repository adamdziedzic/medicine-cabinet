package info.adamdziedzic.pillstack.application

import info.adamdziedzic.pillstack.domain.model.PushSubscription
import info.adamdziedzic.pillstack.domain.model.PushSubscriptionId
import info.adamdziedzic.pillstack.domain.port.`in`.SubscribePushCommand
import info.adamdziedzic.pillstack.domain.port.`in`.SubscribePushUseCase
import info.adamdziedzic.pillstack.domain.port.out.PushSubscriptionRepository
import java.time.Instant

class PushSubscriptionService(
    private val pushSubscriptionRepository: PushSubscriptionRepository
) : SubscribePushUseCase {

    override fun subscribe(command: SubscribePushCommand): PushSubscription {
        pushSubscriptionRepository.deleteByEndpoint(command.endpoint)
        val subscription = PushSubscription(
            id = PushSubscriptionId.random(),
            userId = command.userId,
            endpoint = command.endpoint,
            p256dh = command.p256dh,
            auth = command.auth,
            createdAt = Instant.now()
        )
        return pushSubscriptionRepository.save(subscription)
    }
}
