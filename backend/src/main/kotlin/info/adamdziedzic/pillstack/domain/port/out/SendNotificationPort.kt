package info.adamdziedzic.pillstack.domain.port.out

import info.adamdziedzic.pillstack.domain.model.PushSubscription

interface SendNotificationPort {
    fun send(
        subscription: PushSubscription,
        title: String,
        body: String,
        data: Map<String, String>
    )
}
