package info.adamdziedzic.pillstack.infrastructure.adapter.persistence

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import java.time.Instant
import java.util.UUID

interface SpringDataMagicLinkTokenRepository : JpaRepository<MagicLinkTokenEntity, UUID> {
    fun findByToken(token: UUID): MagicLinkTokenEntity?
    fun deleteByToken(token: UUID)

    @Modifying
    @Query("DELETE FROM MagicLinkTokenEntity t WHERE t.expiresAt < :now")
    fun deleteByExpiresAtBefore(now: Instant): Int
}
