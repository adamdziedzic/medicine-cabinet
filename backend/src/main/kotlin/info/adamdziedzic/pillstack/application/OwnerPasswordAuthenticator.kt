package info.adamdziedzic.pillstack.application

import info.adamdziedzic.pillstack.domain.model.UserId
import info.adamdziedzic.pillstack.domain.port.out.UserRepository
import org.springframework.security.crypto.password.PasswordEncoder

class OwnerPasswordAuthenticator(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder,
    private val passwordHash: String
) {

    fun authenticate(password: String): UserId {
        if (!passwordEncoder.matches(password, passwordHash)) {
            throw InvalidPasswordException()
        }
        return userRepository.findAll().singleOrNull()?.id
            ?: throw IllegalStateException("Owner account is not initialized")
    }
}
