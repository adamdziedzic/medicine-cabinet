package info.adamdziedzic.pillstack.application

import info.adamdziedzic.pillstack.domain.model.AppUser
import info.adamdziedzic.pillstack.domain.model.MagicLinkToken
import info.adamdziedzic.pillstack.domain.model.TimeSlotConfiguration
import info.adamdziedzic.pillstack.domain.model.UserId
import info.adamdziedzic.pillstack.domain.port.out.MagicLinkTokenRepository
import info.adamdziedzic.pillstack.domain.port.out.TimeSlotConfigurationRepository
import info.adamdziedzic.pillstack.domain.port.out.SendMagicLinkEmailPort
import info.adamdziedzic.pillstack.domain.port.out.UserRepository
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.any
import org.mockito.kotlin.argThat
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import java.time.Instant
import java.time.LocalTime
import java.util.UUID

@ExtendWith(MockitoExtension::class)
class MagicLinkServiceTest {

    @Mock
    lateinit var userRepository: UserRepository

    @Mock
    lateinit var magicLinkTokenRepository: MagicLinkTokenRepository

    @Mock
    lateinit var timeSlotConfigurationRepository: TimeSlotConfigurationRepository

    @Mock
    lateinit var sendMagicLinkEmailPort: SendMagicLinkEmailPort

    lateinit var service: MagicLinkService

    @BeforeEach
    fun setUp() {
        service = MagicLinkService(
            userRepository,
            magicLinkTokenRepository,
            timeSlotConfigurationRepository,
            sendMagicLinkEmailPort,
            "https://app.example.com"
        )
    }

    private fun anUser(
        id: UserId = UserId.random(),
        email: String = "test@example.com"
    ) = AppUser(id, email)

    private fun aToken(
        userId: UserId = UserId.random(),
        expiresAt: Instant = Instant.now().plusSeconds(900)
    ) = MagicLinkToken(userId = userId, expiresAt = expiresAt)

    @Test
    fun `should generate token for existing user and send email`() {
        val user = anUser()
        whenever(userRepository.findByEmail("test@example.com")).thenReturn(user)
        whenever(magicLinkTokenRepository.save(any())).thenAnswer { it.arguments[0] }

        service.generateLink("test@example.com")

        verify(magicLinkTokenRepository).save(argThat<MagicLinkToken> { userId == user.id })
        verify(sendMagicLinkEmailPort).sendMagicLink(
            argThat { equals("test@example.com") },
            argThat { startsWith("https://app.example.com/auth/verify?token=") }
        )
    }

    @Test
    fun `should create new user when email not found`() {
        whenever(userRepository.findByEmail("new@example.com")).thenReturn(null)
        whenever(userRepository.save(any())).thenAnswer { it.arguments[0] }
        whenever(magicLinkTokenRepository.save(any())).thenAnswer { it.arguments[0] }

        service.generateLink("new@example.com")

        verify(userRepository).save(argThat<AppUser> { email == "new@example.com" })
        verify(magicLinkTokenRepository).save(any())
        verify(sendMagicLinkEmailPort).sendMagicLink(
            argThat { equals("new@example.com") },
            argThat { startsWith("https://app.example.com/auth/verify?token=") }
        )
    }

    @Test
    fun `should create default time slots for new user`() {
        val user = anUser(email = "new@example.com")
        whenever(userRepository.findByEmail("new@example.com")).thenReturn(null)
        whenever(userRepository.save(any())).thenReturn(user)
        whenever(magicLinkTokenRepository.save(any())).thenAnswer { it.arguments[0] }

        service.generateLink("new@example.com")

        verify(timeSlotConfigurationRepository).save(argThat<TimeSlotConfiguration> {
            userId == user.id && morningTime == LocalTime.of(8, 0) && eveningTime == LocalTime.of(20, 0)
        })
    }

    @Test
    fun `should not overwrite time slots for existing user`() {
        whenever(userRepository.findByEmail("test@example.com")).thenReturn(anUser())
        whenever(magicLinkTokenRepository.save(any())).thenAnswer { it.arguments[0] }

        service.generateLink("test@example.com")

        verify(timeSlotConfigurationRepository, never()).save(any())
    }

    @Test
    fun `should validate valid token and return userId`() {
        val userId = UserId.random()
        val token = aToken(userId = userId)
        whenever(magicLinkTokenRepository.findByToken(token.token)).thenReturn(token)

        val result = service.validateToken(token.token.toString())

        assertThat(result).isEqualTo(userId)
    }

    @Test
    fun `should reject expired token`() {
        val token = aToken(expiresAt = Instant.now().minusSeconds(60))
        whenever(magicLinkTokenRepository.findByToken(token.token)).thenReturn(token)

        assertThatThrownBy { service.validateToken(token.token.toString()) }
            .isInstanceOf(InvalidTokenException::class.java)
    }

    @Test
    fun `should reject unknown token`() {
        val unknownToken = UUID.randomUUID()
        whenever(magicLinkTokenRepository.findByToken(unknownToken)).thenReturn(null)

        assertThatThrownBy { service.validateToken(unknownToken.toString()) }
            .isInstanceOf(InvalidTokenException::class.java)
    }

    @Test
    fun `should delete token after successful validation`() {
        val token = aToken()
        whenever(magicLinkTokenRepository.findByToken(token.token)).thenReturn(token)

        service.validateToken(token.token.toString())

        verify(magicLinkTokenRepository).deleteByToken(token.token)
    }
}
