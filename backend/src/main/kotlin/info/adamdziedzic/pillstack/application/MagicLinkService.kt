package info.adamdziedzic.pillstack.application

import info.adamdziedzic.pillstack.domain.model.AppUser
import info.adamdziedzic.pillstack.domain.model.MagicLinkToken
import info.adamdziedzic.pillstack.domain.model.UserId
import info.adamdziedzic.pillstack.domain.port.`in`.GenerateMagicLinkUseCase
import info.adamdziedzic.pillstack.domain.port.`in`.ValidateMagicLinkUseCase
import info.adamdziedzic.pillstack.domain.port.out.MagicLinkTokenRepository
import info.adamdziedzic.pillstack.domain.port.out.SendEmailPort
import info.adamdziedzic.pillstack.domain.port.out.UserRepository
import java.time.Instant
import java.util.UUID

class MagicLinkService(
    private val userRepository: UserRepository,
    private val magicLinkTokenRepository: MagicLinkTokenRepository,
    private val sendEmailPort: SendEmailPort
) : GenerateMagicLinkUseCase, ValidateMagicLinkUseCase {

    companion object {
        private const val TOKEN_TTL_MINUTES = 15L
    }

    override fun generateLink(email: String) {
        val user = userRepository.findByEmail(email)
            ?: userRepository.save(AppUser(id = UserId.random(), email = email))

        val token = MagicLinkToken(
            userId = user.id,
            expiresAt = Instant.now().plusSeconds(TOKEN_TTL_MINUTES * 60)
        )
        magicLinkTokenRepository.save(token)

        sendEmailPort.send(
            to = email,
            subject = "PillStack — link logowania",
            body = "Kliknij aby się zalogować: /auth/verify?token=${token.token}"
        )
    }

    override fun validateToken(token: String): UserId {
        val uuid = try {
            UUID.fromString(token)
        } catch (e: IllegalArgumentException) {
            throw InvalidTokenException("Nieprawidłowy format tokenu")
        }

        val magicLinkToken = magicLinkTokenRepository.findByToken(uuid)
            ?: throw InvalidTokenException("Token nie istnieje")

        if (magicLinkToken.isExpired()) {
            magicLinkTokenRepository.deleteByToken(uuid)
            throw InvalidTokenException("Token wygasł")
        }

        magicLinkTokenRepository.deleteByToken(uuid)
        return magicLinkToken.userId
    }
}
