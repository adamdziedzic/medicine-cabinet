package info.adamdziedzic.pillstack.infrastructure.configuration

import info.adamdziedzic.pillstack.domain.port.`in`.CheckLowStockUseCase
import org.slf4j.LoggerFactory
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component

@Component
class LowStockAlertScheduler(
    private val checkLowStockUseCase: CheckLowStockUseCase
) {

    private val log = LoggerFactory.getLogger(LowStockAlertScheduler::class.java)

    @Scheduled(
        cron = "\${pillstack.schedule.low-stock-check:0 0 12 * * *}",
        zone = "Europe/Warsaw"
    )
    fun checkLowStock() {
        log.info("Triggering daily low stock check")
        checkLowStockUseCase.checkAndNotify()
    }
}
