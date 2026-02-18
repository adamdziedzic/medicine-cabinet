package info.adamdziedzic.pillstack.infrastructure.adapter.persistence

import info.adamdziedzic.pillstack.domain.model.TimeSlotConfiguration
import info.adamdziedzic.pillstack.domain.model.UserId
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import org.springframework.context.annotation.Import
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.context.ContextConfiguration
import java.time.LocalTime

@DataJpaTest
@ActiveProfiles("test")
@ContextConfiguration(classes = [info.adamdziedzic.pillstack.PillStackTestApplication::class])
@Import(TimeSlotConfigurationPersistenceAdapter::class)
class TimeSlotConfigurationPersistenceTest {

    @Autowired
    private lateinit var timeSlotConfigurationRepository: TimeSlotConfigurationPersistenceAdapter

    private fun aTimeSlotConfiguration(
        userId: UserId = UserId.random(),
        morningTime: LocalTime = LocalTime.of(7, 30),
        eveningTime: LocalTime = LocalTime.of(21, 0)
    ) = TimeSlotConfiguration(userId, morningTime, eveningTime)

    @Test
    fun `should save and load time slot configuration`() {
        val userId = UserId.random()
        val configuration = aTimeSlotConfiguration(userId)
        val saved = timeSlotConfigurationRepository.save(configuration)
        val loaded = timeSlotConfigurationRepository.findByUserId(userId)
        assertThat(saved).isEqualTo(configuration)
        assertThat(loaded).isEqualTo(configuration)
    }
}
