package info.adamdziedzic.pillstack.infrastructure.adapter.persistence

import info.adamdziedzic.pillstack.domain.model.*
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
@Import(AuditLogPersistenceAdapter::class)
class AuditLogPersistenceAdapterTest {

    @Autowired
    private lateinit var auditLogRepository: AuditLogPersistenceAdapter

    private fun anEntry(
        userId: UserId = UserId.random(),
        eventType: EventType = EventType.TAKE,
        description: String = "Took morning medications",
        timestamp: Instant = Instant.parse("2026-01-15T08:00:00Z"),
        slotName: String? = "Morning"
    ) = AuditLogEntry(AuditLogEntryId.random(), userId, eventType, description, timestamp, slotName)

    @Test
    fun `should save and load audit log entry with full round-trip`() {
        val entry = anEntry()

        val saved = auditLogRepository.save(entry)
        val loaded = auditLogRepository.findAllByUserId(entry.userId)

        assertThat(loaded).hasSize(1)
        assertThat(loaded.first()).isEqualTo(entry)
    }

    @Test
    fun `should find all entries for specific user`() {
        val user1 = UserId.random()
        val user2 = UserId.random()
        auditLogRepository.save(anEntry(userId = user1, description = "Took morning"))
        auditLogRepository.save(anEntry(userId = user1, description = "Skipped evening"))
        auditLogRepository.save(anEntry(userId = user2, description = "Purchased aspirin"))

        val user1Entries = auditLogRepository.findAllByUserId(user1)
        val user2Entries = auditLogRepository.findAllByUserId(user2)

        assertThat(user1Entries).hasSize(2)
        assertThat(user2Entries).hasSize(1)
    }

    @Test
    fun `should persist entry without slot name`() {
        val entry = anEntry(eventType = EventType.PURCHASE, description = "Bought Aspirin x50", slotName = null)

        auditLogRepository.save(entry)
        val loaded = auditLogRepository.findAllByUserId(entry.userId)

        assertThat(loaded.first().slotName).isNull()
        assertThat(loaded.first().eventType).isEqualTo(EventType.PURCHASE)
    }

    @Test
    fun `should preserve all event types correctly`() {
        val userId = UserId.random()
        EventType.entries.forEach { type ->
            auditLogRepository.save(anEntry(userId = userId, eventType = type, description = "$type event"))
        }

        val loaded = auditLogRepository.findAllByUserId(userId)

        assertThat(loaded.map { it.eventType }).containsExactlyInAnyOrder(*EventType.entries.toTypedArray())
    }

    @Test
    fun `should return empty list for user with no entries`() {
        val result = auditLogRepository.findAllByUserId(UserId.random())
        assertThat(result).isEmpty()
    }
}
