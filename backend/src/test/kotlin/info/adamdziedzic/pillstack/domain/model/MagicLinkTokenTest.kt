package info.adamdziedzic.pillstack.domain.model

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import java.time.Instant

class MagicLinkTokenTest {

    @Test
    fun `should create token with expiration`() {
        val expiresAt = Instant.now().plusSeconds(900)
        val token = MagicLinkToken(userId = UserId.random(), expiresAt = expiresAt)

        assertThat(token.token).isNotNull()
        assertThat(token.expiresAt).isEqualTo(expiresAt)
    }

    @Test
    fun `should detect expired token`() {
        val token = MagicLinkToken(userId = UserId.random(), expiresAt = Instant.now().minusSeconds(1))

        assertThat(token.isExpired()).isTrue()
    }

    @Test
    fun `should detect valid (non-expired) token`() {
        val token = MagicLinkToken(userId = UserId.random(), expiresAt = Instant.now().plusSeconds(900))

        assertThat(token.isExpired()).isFalse()
    }
}
