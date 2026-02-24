package info.adamdziedzic.pillstack.infrastructure.adapter.persistence

import info.adamdziedzic.pillstack.domain.model.MagicLinkToken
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
@Import(MagicLinkTokenPersistenceAdapter::class)
class MagicLinkTokenPersistenceAdapterTest {

    @Autowired
    private lateinit var adapter: MagicLinkTokenPersistenceAdapter

    private fun aToken(
        userId: UserId = UserId.random(),
        expiresAt: Instant = Instant.parse("2026-03-01T12:00:00Z")
    ) = MagicLinkToken(userId = userId, expiresAt = expiresAt)

    @Test
    fun `should save and find token by UUID`() {
        val token = aToken()

        adapter.save(token)
        val found = adapter.findByToken(token.token)

        assertThat(found).isNotNull
        assertThat(found!!.token).isEqualTo(token.token)
        assertThat(found.userId).isEqualTo(token.userId)
    }

    @Test
    fun `should return null when token not found`() {
        assertThat(adapter.findByToken(java.util.UUID.randomUUID())).isNull()
    }

    @Test
    fun `should delete token by UUID`() {
        val token = aToken()
        adapter.save(token)

        adapter.deleteByToken(token.token)

        assertThat(adapter.findByToken(token.token)).isNull()
    }

    @Test
    fun `should preserve expiresAt timestamp`() {
        val expiresAt = Instant.parse("2026-06-15T20:30:00Z")
        val token = aToken(expiresAt = expiresAt)

        adapter.save(token)
        val found = adapter.findByToken(token.token)

        assertThat(found!!.expiresAt).isEqualTo(expiresAt)
    }
}
