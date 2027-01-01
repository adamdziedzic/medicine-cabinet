package info.adamdziedzic.pillstack.application

import ch.qos.logback.classic.Logger
import ch.qos.logback.classic.spi.ILoggingEvent
import ch.qos.logback.core.read.ListAppender
import info.adamdziedzic.pillstack.domain.model.PushSubscription
import info.adamdziedzic.pillstack.domain.model.PushSubscriptionId
import info.adamdziedzic.pillstack.domain.model.TimeSlotConfiguration
import info.adamdziedzic.pillstack.domain.model.UserId
import info.adamdziedzic.pillstack.domain.port.out.PushSubscriptionRepository
import info.adamdziedzic.pillstack.domain.port.out.SendNotificationPort
import info.adamdziedzic.pillstack.domain.port.out.TimeSlotConfigurationRepository
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.slf4j.LoggerFactory
import org.mockito.kotlin.any
import org.mockito.kotlin.doThrow
import org.mockito.kotlin.eq
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.assertj.core.api.Assertions.assertThat
import java.time.Instant
import java.time.LocalTime

@ExtendWith(MockitoExtension::class)
class DoseReminderServiceTest {

    @Mock
    lateinit var timeSlotConfigurationRepository: TimeSlotConfigurationRepository

    @Mock
    lateinit var pushSubscriptionRepository: PushSubscriptionRepository

    @Mock
    lateinit var sendNotificationPort: SendNotificationPort

    @InjectMocks
    lateinit var service: DoseReminderService

    private fun aConfig(userId: UserId = UserId.random()) = TimeSlotConfiguration(
        userId = userId,
        morningTime = LocalTime.of(8, 0),
        eveningTime = LocalTime.of(20, 0)
    )

    private fun aSubscription(userId: UserId) = PushSubscription(
        id = PushSubscriptionId.random(),
        userId = userId,
        endpoint = "https://push.example.com/sub/1",
        p256dh = "key-p256dh",
        auth = "key-auth",
        createdAt = Instant.now()
    )

    @Test
    fun `should send notification to all subscriptions for users with Morning slot`() {
        val userId = UserId.random()
        val config = aConfig(userId)
        val subscription = aSubscription(userId)
        whenever(timeSlotConfigurationRepository.findAll()).thenReturn(listOf(config))
        whenever(pushSubscriptionRepository.findAllByUserId(userId)).thenReturn(listOf(subscription))

        service.sendRemindersForSlot("Morning")

        verify(sendNotificationPort).send(eq(subscription), eq("PillStack — Rano"), any(), any())
    }

    @Test
    fun `should include slot name in reminder data`() {
        val userId = UserId.random()
        val subscription = aSubscription(userId)
        whenever(timeSlotConfigurationRepository.findAll()).thenReturn(listOf(aConfig(userId)))
        whenever(pushSubscriptionRepository.findAllByUserId(userId)).thenReturn(listOf(subscription))

        service.sendRemindersForSlot("Morning")

        verify(sendNotificationPort).send(eq(subscription), eq("PillStack — Rano"), any(), eq(mapOf("slot" to "Morning")))
    }

    @Test
    fun `should not send notification when user has no push subscriptions`() {
        val userId = UserId.random()
        whenever(timeSlotConfigurationRepository.findAll()).thenReturn(listOf(aConfig(userId)))
        whenever(pushSubscriptionRepository.findAllByUserId(userId)).thenReturn(emptyList())

        service.sendRemindersForSlot("Morning")

        verify(sendNotificationPort, never()).send(any(), any(), any(), any())
    }

    @Test
    fun `should log when configured users have no push subscriptions`() {
        val userId = UserId.random()
        whenever(timeSlotConfigurationRepository.findAll()).thenReturn(listOf(aConfig(userId)))
        whenever(pushSubscriptionRepository.findAllByUserId(userId)).thenReturn(emptyList())

        val messages = captureServiceLogs { service.sendRemindersForSlot("Morning") }

        assertThat(messages).contains(
            "Morning reminder dispatch totals: users=1 subscriptions=0 sent=0 failed=0 usersWithoutSubscriptions=1 failureTypes={}"
        )
    }

    @Test
    fun `should count failed and successful notification sends`() {
        val userId = UserId.random()
        val failedSubscription = aSubscription(userId)
        val successfulSubscription = aSubscription(userId)
        whenever(timeSlotConfigurationRepository.findAll()).thenReturn(listOf(aConfig(userId)))
        whenever(pushSubscriptionRepository.findAllByUserId(userId))
            .thenReturn(listOf(failedSubscription, successfulSubscription))
        doThrow(IllegalStateException())
            .whenever(sendNotificationPort)
            .send(eq(failedSubscription), any(), any(), any())

        val messages = captureServiceLogs { service.sendRemindersForSlot("Morning") }

        assertThat(messages).contains(
            "Morning reminder dispatch totals: users=1 subscriptions=2 sent=1 failed=1 usersWithoutSubscriptions=0 failureTypes={IllegalStateException=1}"
        )
    }

    @Test
    fun `should send to multiple users with subscriptions`() {
        val user1 = UserId.random()
        val user2 = UserId.random()
        val sub1 = aSubscription(user1)
        val sub2 = aSubscription(user2)
        whenever(timeSlotConfigurationRepository.findAll()).thenReturn(listOf(aConfig(user1), aConfig(user2)))
        whenever(pushSubscriptionRepository.findAllByUserId(user1)).thenReturn(listOf(sub1))
        whenever(pushSubscriptionRepository.findAllByUserId(user2)).thenReturn(listOf(sub2))

        service.sendRemindersForSlot("Morning")

        verify(sendNotificationPort).send(eq(sub1), any(), any(), any())
        verify(sendNotificationPort).send(eq(sub2), any(), any(), any())
    }

    private fun captureServiceLogs(action: () -> Unit): List<String> {
        val logger = LoggerFactory.getLogger(DoseReminderService::class.java) as Logger
        val appender = ListAppender<ILoggingEvent>().apply {
            context = logger.loggerContext
            start()
        }
        logger.addAppender(appender)
        try {
            action()
            return appender.list.map { it.formattedMessage }
        } finally {
            logger.detachAppender(appender)
            appender.stop()
        }
    }
}
