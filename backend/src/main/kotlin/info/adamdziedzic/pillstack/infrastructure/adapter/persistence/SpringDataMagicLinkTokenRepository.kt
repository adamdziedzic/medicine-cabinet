package info.adamdziedzic.pillstack.infrastructure.adapter.persistence

import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface SpringDataMagicLinkTokenRepository : JpaRepository<MagicLinkTokenEntity, UUID> {
    fun findByToken(token: UUID): MagicLinkTokenEntity?
    fun deleteByToken(token: UUID)
}
