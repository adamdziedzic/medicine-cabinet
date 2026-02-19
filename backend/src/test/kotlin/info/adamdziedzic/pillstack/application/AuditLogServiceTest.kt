package info.adamdziedzic.pillstack.application

import info.adamdziedzic.pillstack.domain.model.AuditLogEntry
import info.adamdziedzic.pillstack.domain.model.AuditLogEntryId
import info.adamdziedzic.pillstack.domain.model.EventType
import info.adamdziedzic.pillstack.domain.model.UserId
import info.adamdziedzic.pillstack.domain.port.`in`.RecordEventCommand
import info.adamdziedzic.pillstack.domain.port.out.AuditLogRepository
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
import java.time.Instant

@ExtendWith(MockitoExtension::class)
class AuditLogServiceTest {

    @Mock
    private lateinit var auditLogRepository: AuditLogRepository

    @InjectMocks
    private lateinit var auditLogService: AuditLogService

    private val userId = UserId.random()

    @Test
    fun `should record event and persist it`() {
        val command = RecordEventCommand(userId, EventType.TAKE, "Batch Rano: Aspirin -1", slotName = "Morning")
        whenever(auditLogRepository.save(any())).thenAnswer { it.getArgument(0) as AuditLogEntry }

        val result = auditLogService.record(command)

        assertThat(result.userId).isEqualTo(userId)
        assertThat(result.eventType).isEqualTo(EventType.TAKE)
        assertThat(result.description).isEqualTo("Batch Rano: Aspirin -1")
        assertThat(result.slotName).isEqualTo("Morning")
        assertThat(result.timestamp).isBeforeOrEqualTo(Instant.now())
        verify(auditLogRepository).save(any())
    }

    @Test
    fun `should list events for user sorted by timestamp descending`() {
        val older = anEntry(timestamp = Instant.parse("2026-01-01T08:00:00Z"))
        val newer = anEntry(timestamp = Instant.parse("2026-01-02T08:00:00Z"))
        whenever(auditLogRepository.findAllByUserId(userId)).thenReturn(listOf(older, newer))

        val result = auditLogService.listEvents(userId)

        assertThat(result).containsExactly(newer, older)
    }

    @Test
    fun `should record purchase event without slot name`() {
        val command = RecordEventCommand(userId, EventType.PURCHASE, "Aspirin: +30 szt.")
        val captor = argumentCaptor<AuditLogEntry>()
        whenever(auditLogRepository.save(any())).thenAnswer { it.getArgument(0) as AuditLogEntry }

        auditLogService.record(command)

        verify(auditLogRepository).save(captor.capture())
        assertThat(captor.firstValue.slotName).isNull()
        assertThat(captor.firstValue.eventType).isEqualTo(EventType.PURCHASE)
    }

    private fun anEntry(
        eventType: EventType = EventType.TAKE,
        description: String = "test",
        timestamp: Instant = Instant.now(),
        slotName: String? = "Morning"
    ) = AuditLogEntry(AuditLogEntryId.random(), userId, eventType, description, timestamp, slotName)
}
