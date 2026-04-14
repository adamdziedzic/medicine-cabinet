package info.adamdziedzic.pillstack.infrastructure.adapter.email

import info.adamdziedzic.pillstack.domain.port.out.SendEmailPort
import org.slf4j.LoggerFactory
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean
import org.springframework.stereotype.Component

@Component
@ConditionalOnMissingBean(SendGridEmailAdapter::class)
class ConsoleEmailAdapter : SendEmailPort {

    private val log = LoggerFactory.getLogger(ConsoleEmailAdapter::class.java)

    override fun send(to: String, subject: String, body: String) {
        log.info("========== EMAIL ==========")
        log.info("Do: $to")
        log.info("Temat: $subject")
        log.info("Treść: $body")
        log.info("===========================")
    }
}
