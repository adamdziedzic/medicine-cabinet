package info.adamdziedzic.pillstack.infrastructure.adapter.persistence

import info.adamdziedzic.pillstack.domain.model.PushSubscription
import info.adamdziedzic.pillstack.domain.model.PushSubscriptionId
import info.adamdziedzic.pillstack.domain.model.UserId
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import org.springframework.context.annotation.Import
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.context.ContextConfiguration
import java.time.Instant

@DataJpaTest
@ActiveProfiles("test")
@ContextConfiguration(classes = [info.adamdziedzic.pillstack.PillStackTestApplication::class])
@Import(PushSubscriptionPersistenceAdapter::class)
class PushSubscriptionPersistenceAdapterTest {

    @Autowired
    private lateinit var adapter: PushSubscriptionPersistenceAdapter

    private fun aSubscription(
        userId: UserId = UserId.random(),
        endpoint: String = "https://fcm.googleapis.com/fcm/send/test-123",
        p256dh: String = "BNcRd...",
        auth: String = "tBHI...",
        createdAt: Instant = Instant.parse("2026-01-15T08:00:00Z")
    ) = PushSubscription(PushSubscriptionId.random(), userId, endpoint, p256dh, auth, createdAt)

    @Test
    fun `should save and load push subscription with full round-trip`() {
        val subscription = aSubscription()

        adapter.save(subscription)
        val loaded = adapter.findAllByUserId(subscription.userId)

        assertThat(loaded).hasSize(1)
        assertThat(loaded.first()).isEqualTo(subscription)
    }

    @Test
    fun `should find all subscriptions for specific user`() {
        val user1 = UserId.random()
        val user2 = UserId.random()
        adapter.save(aSubscription(userId = user1, endpoint = "https://push.example.com/1"))
        adapter.save(aSubscription(userId = user1, endpoint = "https://push.example.com/2"))
        adapter.save(aSubscription(userId = user2, endpoint = "https://push.example.com/3"))

        assertThat(adapter.findAllByUserId(user1)).hasSize(2)
        assertThat(adapter.findAllByUserId(user2)).hasSize(1)
    }

    @Test
    fun `should delete subscription by endpoint`() {
        val userId = UserId.random()
        adapter.save(aSubscription(userId = userId, endpoint = "https://push.example.com/old"))
        adapter.save(aSubscription(userId = userId, endpoint = "https://push.example.com/keep"))

        adapter.deleteByEndpoint("https://push.example.com/old")

        val remaining = adapter.findAllByUserId(userId)
        assertThat(remaining).hasSize(1)
        assertThat(remaining.first().endpoint).isEqualTo("https://push.example.com/keep")
    }

    @Test
    fun `should return empty list for user with no subscriptions`() {
        assertThat(adapter.findAllByUserId(UserId.random())).isEmpty()
    }
}
