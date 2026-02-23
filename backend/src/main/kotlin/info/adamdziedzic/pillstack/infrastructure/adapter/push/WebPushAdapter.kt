package info.adamdziedzic.pillstack.infrastructure.adapter.push

import info.adamdziedzic.pillstack.domain.model.PushSubscription
import info.adamdziedzic.pillstack.domain.port.out.SendNotificationPort
import nl.martijndwars.webpush.Notification
import nl.martijndwars.webpush.PushService
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component

@Component
class WebPushAdapter(
    private val pushService: PushService
) : SendNotificationPort {

    private val log = LoggerFactory.getLogger(WebPushAdapter::class.java)

    override fun send(subscription: PushSubscription, title: String, body: String) {
        val payload = """{"title":"$title","body":"$body"}"""
        val notification = Notification(
            subscription.endpoint,
            subscription.p256dh,
            subscription.auth,
            payload.toByteArray()
        )
        pushService.send(notification)
        log.debug("Push sent to {}", subscription.endpoint)
    }
}
