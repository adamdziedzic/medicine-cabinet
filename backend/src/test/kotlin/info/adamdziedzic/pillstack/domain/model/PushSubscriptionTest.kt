package info.adamdziedzic.pillstack.domain.model

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import java.time.Instant

class PushSubscriptionTest {

    private val userId = UserId.random()

    @Test
    fun `should create push subscription with endpoint and keys`() {
        val subscription = aPushSubscription(userId = userId)

        assertThat(subscription.endpoint).isEqualTo("https://fcm.googleapis.com/fcm/send/test-123")
        assertThat(subscription.p256dh).isEqualTo("BNcRd...")
        assertThat(subscription.auth).isEqualTo("tBHI...")
    }

    @Test
    fun `should store user association`() {
        val subscription = aPushSubscription(userId = userId)

        assertThat(subscription.userId).isEqualTo(userId)
    }

    @Test
    fun `should have creation timestamp`() {
        val before = Instant.now()
        val subscription = aPushSubscription(userId = userId, createdAt = Instant.now())

        assertThat(subscription.createdAt).isAfterOrEqualTo(before)
    }

    @Test
    fun `should generate unique ids`() {
        val id1 = PushSubscriptionId.random()
        val id2 = PushSubscriptionId.random()

        assertThat(id1).isNotEqualTo(id2)
    }

    private fun aPushSubscription(
        userId: UserId = UserId.random(),
        endpoint: String = "https://fcm.googleapis.com/fcm/send/test-123",
        p256dh: String = "BNcRd...",
        auth: String = "tBHI...",
        createdAt: Instant = Instant.now()
    ) = PushSubscription(
        id = PushSubscriptionId.random(),
        userId = userId,
        endpoint = endpoint,
        p256dh = p256dh,
        auth = auth,
        createdAt = createdAt
    )
}
