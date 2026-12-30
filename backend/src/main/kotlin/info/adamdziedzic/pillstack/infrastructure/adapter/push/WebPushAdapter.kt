package info.adamdziedzic.pillstack.infrastructure.adapter.push

import info.adamdziedzic.pillstack.domain.model.PushSubscription
import info.adamdziedzic.pillstack.domain.port.out.SendNotificationPort
import com.fasterxml.jackson.databind.ObjectMapper
import nl.martijndwars.webpush.Notification
import nl.martijndwars.webpush.PushService
import nl.martijndwars.webpush.Urgency
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component

@Component
class WebPushAdapter(
    private val pushService: PushService,
    private val objectMapper: ObjectMapper
) : SendNotificationPort {

    private val log = LoggerFactory.getLogger(WebPushAdapter::class.java)

    override fun send(
        subscription: PushSubscription,
        title: String,
        body: String,
        data: Map<String, String>
    ) {
        val payload = objectMapper.writeValueAsString(mapOf("title" to title, "body" to body) + data)
        val notification = Notification(
            subscription.endpoint,
            subscription.p256dh,
            subscription.auth,
            payload,
            Urgency.HIGH
        )
        pushService.send(notification)
        log.debug("Push sent to {}", subscription.endpoint)
    }
}
