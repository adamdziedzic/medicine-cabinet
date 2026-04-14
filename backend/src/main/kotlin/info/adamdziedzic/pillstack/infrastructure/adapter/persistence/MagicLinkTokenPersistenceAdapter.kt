package info.adamdziedzic.pillstack.infrastructure.adapter.persistence

import info.adamdziedzic.pillstack.domain.model.MagicLinkToken
import info.adamdziedzic.pillstack.domain.port.out.MagicLinkTokenRepository
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.util.UUID

@Component
class MagicLinkTokenPersistenceAdapter(
    private val springDataRepository: SpringDataMagicLinkTokenRepository
) : MagicLinkTokenRepository {

    override fun save(token: MagicLinkToken): MagicLinkToken {
        val entity = token.toEntity()
        val savedEntity = springDataRepository.save(entity)
        return savedEntity.toDomain()
    }

    override fun findByToken(token: UUID): MagicLinkToken? {
        return springDataRepository.findByToken(token)?.toDomain()
    }

    @Transactional
    override fun deleteByToken(token: UUID) {
        springDataRepository.deleteByToken(token)
    }

    @Transactional
    override fun deleteExpiredTokens(now: Instant): Int {
        return springDataRepository.deleteByExpiresAtBefore(now)
    }
}
