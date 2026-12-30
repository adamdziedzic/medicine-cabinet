package info.adamdziedzic.pillstack.domain.model

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import java.time.Instant

class AuditLogEntryTest {

    private val userId = UserId.random()

    @Test
    fun `should create log entry with timestamp`() {
        val before = Instant.now()
        val entry = AuditLogEntry(
            id = AuditLogEntryId.random(),
            userId = userId,
            eventType = EventType.TAKE,
            description = "Batch Rano: Aspirin -1, Vitamin D -1",
            timestamp = Instant.now()
        )

        assertThat(entry.timestamp).isAfterOrEqualTo(before)
        assertThat(entry.description).contains("Aspirin")
    }

    @Test
    fun `should categorize event type`() {
        val entries = EventType.entries

        assertThat(entries).containsExactlyInAnyOrder(
            EventType.CREATE, EventType.TAKE, EventType.SKIP, EventType.PURCHASE, EventType.EDIT, EventType.NOTIFICATION
        )
    }

    @Test
    fun `should store optional slot name`() {
        val entry = AuditLogEntry(
            id = AuditLogEntryId.random(),
            userId = userId,
            eventType = EventType.TAKE,
            description = "Batch Rano: Aspirin -1",
            timestamp = Instant.now(),
            slotName = "Morning"
        )

        assertThat(entry.slotName).isEqualTo("Morning")
    }

    @Test
    fun `should allow entry without slot name`() {
        val entry = AuditLogEntry(
            id = AuditLogEntryId.random(),
            userId = userId,
            eventType = EventType.PURCHASE,
            description = "Aspirin: +30 szt.",
            timestamp = Instant.now()
        )

        assertThat(entry.slotName).isNull()
    }
}
