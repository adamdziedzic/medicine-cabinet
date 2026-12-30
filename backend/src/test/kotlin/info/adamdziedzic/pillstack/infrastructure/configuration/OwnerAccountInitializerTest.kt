package info.adamdziedzic.pillstack.infrastructure.configuration

import info.adamdziedzic.pillstack.domain.model.AppUser
import info.adamdziedzic.pillstack.domain.model.TimeSlotConfiguration
import info.adamdziedzic.pillstack.domain.model.UserId
import info.adamdziedzic.pillstack.domain.port.out.TimeSlotConfigurationRepository
import info.adamdziedzic.pillstack.domain.port.out.UserRepository
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.any
import org.mockito.kotlin.argThat
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.springframework.boot.ApplicationArguments
import java.time.LocalTime
import java.util.UUID

@ExtendWith(MockitoExtension::class)
class OwnerAccountInitializerTest {

    @Mock
    lateinit var userRepository: UserRepository

    @Mock
    lateinit var timeSlotConfigurationRepository: TimeSlotConfigurationRepository

    private val ownerEmail = "owner@example.com"

    private fun anInitializer(email: String = ownerEmail) =
        OwnerAccountInitializer(userRepository, timeSlotConfigurationRepository, email)

    private fun anOwner(email: String = ownerEmail) =
        AppUser(UserId(UUID.fromString(PillStackDataSeeder.DEFAULT_USER_ID)), email)

    @Test
    fun `creates owner with default time slots when missing`() {
        whenever(userRepository.findByEmail(ownerEmail)).thenReturn(null)
        whenever(userRepository.save(any())).thenAnswer { it.arguments[0] }
        whenever(timeSlotConfigurationRepository.findByUserId(any())).thenReturn(null)

        anInitializer().run(mock<ApplicationArguments>())

        verify(userRepository).save(argThat<AppUser> { email == ownerEmail })
        verify(timeSlotConfigurationRepository).save(argThat<TimeSlotConfiguration> {
            morningTime == LocalTime.of(9, 0) && eveningTime == LocalTime.of(21, 0)
        })
    }

    @Test
    fun `updates an existing default schedule when reminder times change`() {
        val owner = anOwner()
        whenever(userRepository.findByEmail(ownerEmail)).thenReturn(owner)
        whenever(timeSlotConfigurationRepository.findByUserId(owner.id)).thenReturn(
            TimeSlotConfiguration(owner.id, LocalTime.of(8, 0), LocalTime.of(20, 0))
        )

        anInitializer().run(mock<ApplicationArguments>())

        verify(timeSlotConfigurationRepository).save(argThat<TimeSlotConfiguration> {
            morningTime == LocalTime.of(9, 0) && eveningTime == LocalTime.of(21, 0)
        })
    }

    @Test
    fun `preserves a customized schedule`() {
        val owner = anOwner()
        whenever(userRepository.findByEmail(ownerEmail)).thenReturn(owner)
        whenever(timeSlotConfigurationRepository.findByUserId(owner.id)).thenReturn(
            TimeSlotConfiguration(owner.id, LocalTime.of(7, 30), LocalTime.of(20, 30))
        )

        anInitializer().run(mock<ApplicationArguments>())

        verify(userRepository, never()).save(any())
        verify(timeSlotConfigurationRepository, never()).save(any())
    }

    @Test
    fun `renames existing owner when configured email changes`() {
        val oldOwner = AppUser(UserId(UUID.fromString(PillStackDataSeeder.DEFAULT_USER_ID)), "old@example.com")
        whenever(userRepository.findByEmail(ownerEmail)).thenReturn(null)
        whenever(userRepository.findAll()).thenReturn(listOf(oldOwner))

        anInitializer().run(mock<ApplicationArguments>())

        verify(userRepository).save(argThat<AppUser> { id == oldOwner.id && email == ownerEmail })
    }

    @Test
    fun `renames single legacy account when owner id is different`() {
        val legacyOwner = AppUser(UserId.random(), "old@example.com")
        whenever(userRepository.findByEmail(ownerEmail)).thenReturn(null)
        whenever(userRepository.findAll()).thenReturn(listOf(legacyOwner))

        anInitializer().run(mock<ApplicationArguments>())

        verify(userRepository).save(argThat<AppUser> { id == legacyOwner.id && email == ownerEmail })
    }

    @Test
    fun `rejects blank owner email`() {
        assertThatThrownBy { anInitializer("  ").run(mock<ApplicationArguments>()) }
            .isInstanceOf(IllegalArgumentException::class.java)
            .hasMessageContaining("pillstack.owner.email")
    }
}
