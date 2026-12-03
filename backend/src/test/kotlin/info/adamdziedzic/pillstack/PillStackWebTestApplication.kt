package info.adamdziedzic.pillstack

import info.adamdziedzic.pillstack.infrastructure.configuration.OwnerAccountConfiguration
import info.adamdziedzic.pillstack.infrastructure.configuration.PillStackDataSeederConfiguration
import org.springframework.boot.SpringBootConfiguration
import org.springframework.boot.autoconfigure.EnableAutoConfiguration
import org.springframework.context.annotation.ComponentScan
import org.springframework.context.annotation.FilterType

@SpringBootConfiguration
@EnableAutoConfiguration
@ComponentScan(
    "info.adamdziedzic.pillstack",
    excludeFilters = [ComponentScan.Filter(
        type = FilterType.ASSIGNABLE_TYPE,
        classes = [PillStackDataSeederConfiguration::class, OwnerAccountConfiguration::class]
    )]
)
class PillStackWebTestApplication
