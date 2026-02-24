package info.adamdziedzic.pillstack.application

import info.adamdziedzic.pillstack.domain.model.AppUser
import info.adamdziedzic.pillstack.domain.model.MagicLinkToken
import info.adamdziedzic.pillstack.domain.model.UserId
import info.adamdziedzic.pillstack.domain.port.out.MagicLinkTokenRepository
import info.adamdziedzic.pillstack.domain.port.out.SendEmailPort
import info.adamdziedzic.pillstack.domain.port.out.UserRepository
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.any
import org.mockito.kotlin.argThat
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import java.time.Instant
import java.util.UUID

@ExtendWith(MockitoExtension::class)
class MagicLinkServiceTest {

    @Mock
    lateinit var userRepository: UserRepository

    @Mock
    lateinit var magicLinkTokenRepository: MagicLinkTokenRepository

    @Mock
    lateinit var sendEmailPort: SendEmailPort

    @InjectMocks
    lateinit var service: MagicLinkService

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
        verify(sendEmailPort).send(argThat { equals("test@example.com") }, any(), any())
    }

    @Test
    fun `should create new user when email not found`() {
        whenever(userRepository.findByEmail("new@example.com")).thenReturn(null)
        whenever(userRepository.save(any())).thenAnswer { it.arguments[0] }
        whenever(magicLinkTokenRepository.save(any())).thenAnswer { it.arguments[0] }

        service.generateLink("new@example.com")

        verify(userRepository).save(argThat<AppUser> { email == "new@example.com" })
        verify(magicLinkTokenRepository).save(any())
        verify(sendEmailPort).send(argThat { equals("new@example.com") }, any(), any())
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
