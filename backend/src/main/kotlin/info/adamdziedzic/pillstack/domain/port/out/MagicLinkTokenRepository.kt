package info.adamdziedzic.pillstack.domain.port.out

import info.adamdziedzic.pillstack.domain.model.MagicLinkToken
import java.time.Instant
import java.util.UUID

interface MagicLinkTokenRepository {
    fun save(token: MagicLinkToken): MagicLinkToken
    fun findByToken(token: UUID): MagicLinkToken?
    fun deleteByToken(token: UUID)
    fun deleteExpiredTokens(now: Instant): Int
}
