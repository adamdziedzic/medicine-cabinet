package info.adamdziedzic.pillstack.domain.model

import java.time.Instant
import java.util.UUID

data class MagicLinkToken(
    val token: UUID = UUID.randomUUID(),
    val userId: UserId,
    val expiresAt: Instant
) {
    fun isExpired(): Boolean = Instant.now().isAfter(expiresAt)
}
