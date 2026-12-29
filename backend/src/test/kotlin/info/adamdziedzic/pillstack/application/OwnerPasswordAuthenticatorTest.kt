package info.adamdziedzic.pillstack.application

import info.adamdziedzic.pillstack.domain.model.AppUser
import info.adamdziedzic.pillstack.domain.model.UserId
import info.adamdziedzic.pillstack.domain.port.out.UserRepository
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder

@ExtendWith(MockitoExtension::class)
class OwnerPasswordAuthenticatorTest {

    @Mock
    lateinit var userRepository: UserRepository

    private val encoder = BCryptPasswordEncoder()
    private val ownerId = UserId.random()
    private val password = "Kot-Stol-1666-Polka-Kubek-Czapka"

    private fun authenticator() = OwnerPasswordAuthenticator(userRepository, encoder, encoder.encode(password))

    @Test
    fun `returns owner id for matching password`() {
        whenever(userRepository.findAll()).thenReturn(listOf(AppUser(ownerId, "owner@example.com")))

        assertThat(authenticator().authenticate(password)).isEqualTo(ownerId)
    }

    @Test
    fun `rejects wrong password`() {
        assertThatThrownBy { authenticator().authenticate("wrong") }
            .isInstanceOf(InvalidPasswordException::class.java)
        verify(userRepository, never()).findAll()
    }
}
