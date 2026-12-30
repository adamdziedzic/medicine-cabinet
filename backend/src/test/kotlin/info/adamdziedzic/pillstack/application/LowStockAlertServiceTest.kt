package info.adamdziedzic.pillstack.application

import info.adamdziedzic.pillstack.domain.model.Dosage
import info.adamdziedzic.pillstack.domain.model.EventType
import info.adamdziedzic.pillstack.domain.model.Medication
import info.adamdziedzic.pillstack.domain.model.MedicationId
import info.adamdziedzic.pillstack.domain.model.PushSubscription
import info.adamdziedzic.pillstack.domain.model.PushSubscriptionId
import info.adamdziedzic.pillstack.domain.model.UserId
import info.adamdziedzic.pillstack.domain.port.`in`.RecordEventCommand
import info.adamdziedzic.pillstack.domain.port.`in`.RecordEventUseCase
import info.adamdziedzic.pillstack.domain.port.out.MedicationRepository
import info.adamdziedzic.pillstack.domain.port.out.PushSubscriptionRepository
import info.adamdziedzic.pillstack.domain.port.out.SendNotificationPort
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.any
import org.mockito.kotlin.argThat
import org.mockito.kotlin.eq
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import java.time.Instant

@ExtendWith(MockitoExtension::class)
class LowStockAlertServiceTest {

    @Mock
    lateinit var medicationRepository: MedicationRepository

    @Mock
    lateinit var pushSubscriptionRepository: PushSubscriptionRepository

    @Mock
    lateinit var sendNotificationPort: SendNotificationPort

    @Mock
    lateinit var recordEventUseCase: RecordEventUseCase

    @InjectMocks
    lateinit var service: LowStockAlertService

    private fun aMedication(
        userId: UserId = UserId.random(),
        name: String = "Aspirin",
        stock: Int = 100,
        schedule: Map<String, Dosage> = mapOf("Morning" to Dosage(2), "Evening" to Dosage(1))
    ) = Medication(MedicationId.random(), userId, name, stock, schedule)

    private fun aSubscription(userId: UserId) = PushSubscription(
        id = PushSubscriptionId.random(),
        userId = userId,
        endpoint = "https://push.example.com/sub/1",
        p256dh = "key-p256dh",
        auth = "key-auth",
        createdAt = Instant.now()
    )

    @Test
    fun `should send alert when medication has exactly 60 days remaining`() {
        val userId = UserId.random()
        val medication = aMedication(userId = userId, stock = 180, schedule = mapOf("Morning" to Dosage(2), "Evening" to Dosage(1)))
        val subscription = aSubscription(userId)
        whenever(medicationRepository.findAll()).thenReturn(listOf(medication))
        whenever(pushSubscriptionRepository.findAllByUserId(userId)).thenReturn(listOf(subscription))

        service.checkAndNotify()

        verify(sendNotificationPort).send(eq(subscription), any(), argThat { contains("Aspirin") }, any())
    }

    @Test
    fun `should not send alert when medication has more than 60 days remaining`() {
        val medication = aMedication(stock = 61, schedule = mapOf("Morning" to Dosage(1)))
        whenever(medicationRepository.findAll()).thenReturn(listOf(medication))

        service.checkAndNotify()

        verify(sendNotificationPort, never()).send(any(), any(), any(), any())
    }

    @Test
    fun `should send alert when medication has fewer than 14 days remaining`() {
        val userId = UserId.random()
        val medication = aMedication(stock = 10, schedule = mapOf("Morning" to Dosage(1)))
            .copy(userId = userId)
        val subscription = aSubscription(userId)
        whenever(medicationRepository.findAll()).thenReturn(listOf(medication))
        whenever(pushSubscriptionRepository.findAllByUserId(userId)).thenReturn(listOf(subscription))

        service.checkAndNotify()

        verify(sendNotificationPort).send(eq(subscription), any(), any(), any())
    }

    @Test
    fun `should send one combined notification for all matching medications`() {
        val userId = UserId.random()
        val subscription = aSubscription(userId)
        val medicines = listOf(
            aMedication(userId = userId, name = "Proursan", stock = 60, schedule = mapOf("Morning" to Dosage(1))),
            aMedication(userId = userId, name = "Witamina D", stock = 12, schedule = mapOf("Morning" to Dosage(1)))
        )
        whenever(medicationRepository.findAll()).thenReturn(medicines)
        whenever(pushSubscriptionRepository.findAllByUserId(userId)).thenReturn(listOf(subscription))

        service.checkAndNotify()

        verify(sendNotificationPort).send(
            eq(subscription),
            eq("PillStack — Czas uzupełnić zapas leków"),
            argThat { contains("Witamina D — 12 dni") && contains("Proursan — 60 dni") },
            any()
        )
    }

    @Test
    fun `should send only one push per subscription for multiple matching medications`() {
        val userId = UserId.random()
        val subscription = aSubscription(userId)
        whenever(medicationRepository.findAll()).thenReturn(
            listOf(
                aMedication(userId = userId, name = "Aspirin", stock = 30, schedule = mapOf("Morning" to Dosage(1))),
                aMedication(userId = userId, name = "Ibuprofen", stock = 20, schedule = mapOf("Morning" to Dosage(1)))
            )
        )
        whenever(pushSubscriptionRepository.findAllByUserId(userId)).thenReturn(listOf(subscription))

        service.checkAndNotify()

        verify(sendNotificationPort).send(eq(subscription), any(), any(), any())
    }

    @Test
    fun `should not send alert for medication without dosage schedule`() {
        val medication = aMedication(stock = 30, schedule = emptyMap())
        whenever(medicationRepository.findAll()).thenReturn(listOf(medication))

        service.checkAndNotify()

        verify(sendNotificationPort, never()).send(any(), any(), any(), any())
    }

    @Test
    fun `should send alerts to all subscriptions of a user`() {
        val userId = UserId.random()
        val medication = aMedication(userId = userId, stock = 14, schedule = mapOf("Morning" to Dosage(1)))
        val sub1 = aSubscription(userId)
        val sub2 = aSubscription(userId)
        whenever(medicationRepository.findAll()).thenReturn(listOf(medication))
        whenever(pushSubscriptionRepository.findAllByUserId(userId)).thenReturn(listOf(sub1, sub2))

        service.checkAndNotify()

        verify(sendNotificationPort).send(eq(sub1), any(), any(), any())
        verify(sendNotificationPort).send(eq(sub2), any(), any(), any())
    }

    @Test
    fun `should record audit log entry when low stock alert is sent`() {
        val userId = UserId.random()
        val medication = aMedication(userId = userId, name = "Ibuprofen", stock = 42, schedule = mapOf("Morning" to Dosage(2), "Evening" to Dosage(1)))
        whenever(medicationRepository.findAll()).thenReturn(listOf(medication))
        whenever(pushSubscriptionRepository.findAllByUserId(userId)).thenReturn(listOf(aSubscription(userId)))

        service.checkAndNotify()

        verify(recordEventUseCase).record(argThat<RecordEventCommand> {
            eventType == EventType.NOTIFICATION && description.contains("Ibuprofen") && this.userId == userId
        })
    }

    @Test
    fun `should not record audit log when no low stock medications found`() {
        val medication = aMedication(stock = 100, schedule = mapOf("Morning" to Dosage(1)))
        whenever(medicationRepository.findAll()).thenReturn(listOf(medication))

        service.checkAndNotify()

        verify(recordEventUseCase, never()).record(any())
    }
}
