package info.adamdziedzic.pillstack.domain.port.`in`

import info.adamdziedzic.pillstack.domain.model.PushSubscription

interface SubscribePushUseCase {
    fun subscribe(command: SubscribePushCommand): PushSubscription
}
