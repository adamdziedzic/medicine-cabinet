package info.adamdziedzic.pillstack.application

import info.adamdziedzic.pillstack.domain.model.PushSubscription
import info.adamdziedzic.pillstack.domain.model.PushSubscriptionId
import info.adamdziedzic.pillstack.domain.model.UserId
import info.adamdziedzic.pillstack.domain.port.`in`.SubscribePushCommand
import info.adamdziedzic.pillstack.domain.port.out.PushSubscriptionRepository
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.any
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@ExtendWith(MockitoExtension::class)
class PushSubscriptionServiceTest {

    @Mock
    private lateinit var pushSubscriptionRepository: PushSubscriptionRepository

    @InjectMocks
    private lateinit var pushSubscriptionService: PushSubscriptionService

    private val userId = UserId.random()

    @Test
    fun `should save push subscription to repository`() {
        val command = aCommand()
        whenever(pushSubscriptionRepository.save(any())).thenAnswer { it.getArgument(0) as PushSubscription }

        pushSubscriptionService.subscribe(command)

        verify(pushSubscriptionRepository).save(any())
    }

    @Test
    fun `should map command fields to domain model`() {
        val command = aCommand(endpoint = "https://push.example.com/abc")
        val captor = argumentCaptor<PushSubscription>()
        whenever(pushSubscriptionRepository.save(any())).thenAnswer { it.getArgument(0) as PushSubscription }

        pushSubscriptionService.subscribe(command)

        verify(pushSubscriptionRepository).save(captor.capture())
        assertThat(captor.firstValue.userId).isEqualTo(userId)
        assertThat(captor.firstValue.endpoint).isEqualTo("https://push.example.com/abc")
        assertThat(captor.firstValue.p256dh).isEqualTo("BNcRd...")
        assertThat(captor.firstValue.auth).isEqualTo("tBHI...")
    }

    @Test
    fun `should remove old subscription for same endpoint before saving`() {
        val command = aCommand(endpoint = "https://push.example.com/abc")
        whenever(pushSubscriptionRepository.save(any())).thenAnswer { it.getArgument(0) as PushSubscription }

        pushSubscriptionService.subscribe(command)

        verify(pushSubscriptionRepository).deleteByEndpoint("https://push.example.com/abc")
        verify(pushSubscriptionRepository).save(any())
    }

    private fun aCommand(
        endpoint: String = "https://push.example.com/abc",
        p256dh: String = "BNcRd...",
        auth: String = "tBHI..."
    ) = SubscribePushCommand(userId, endpoint, p256dh, auth)
}
