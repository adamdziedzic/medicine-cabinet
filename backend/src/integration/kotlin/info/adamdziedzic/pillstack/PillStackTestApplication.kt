package info.adamdziedzic.pillstack

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.autoconfigure.domain.EntityScan
import org.springframework.data.jpa.repository.config.EnableJpaRepositories

/**
 * Test application configuration for PillStack integration tests.
 */
@SpringBootApplication
@EntityScan("info.adamdziedzic.pillstack.infrastructure.adapter.persistence")
@EnableJpaRepositories("info.adamdziedzic.pillstack.infrastructure.adapter.persistence")
class PillStackTestApplication
