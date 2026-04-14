package info.adamdziedzic.pillstack.infrastructure.configuration

import info.adamdziedzic.pillstack.domain.port.out.MagicLinkTokenRepository
import org.slf4j.LoggerFactory
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import java.time.Instant

@Component
class TokenCleanupScheduler(
    private val magicLinkTokenRepository: MagicLinkTokenRepository
) {

    private val log = LoggerFactory.getLogger(TokenCleanupScheduler::class.java)

    @Scheduled(cron = "\${pillstack.schedule.token-cleanup:0 0 * * * *}")
    fun cleanupExpiredTokens() {
        val deleted = magicLinkTokenRepository.deleteExpiredTokens(Instant.now())
        if (deleted > 0) {
            log.info("Cleaned up {} expired magic link tokens", deleted)
        }
    }
}
