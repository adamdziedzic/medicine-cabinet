package info.adamdziedzic.pillstack.application

import info.adamdziedzic.pillstack.domain.model.AppUser
import info.adamdziedzic.pillstack.domain.model.MagicLinkToken
import info.adamdziedzic.pillstack.domain.model.TimeSlotConfiguration
import info.adamdziedzic.pillstack.domain.model.UserId
import info.adamdziedzic.pillstack.domain.port.`in`.GenerateMagicLinkUseCase
import info.adamdziedzic.pillstack.domain.port.`in`.ValidateMagicLinkUseCase
import info.adamdziedzic.pillstack.domain.port.out.MagicLinkTokenRepository
import info.adamdziedzic.pillstack.domain.port.out.SendMagicLinkEmailPort
import info.adamdziedzic.pillstack.domain.port.out.TimeSlotConfigurationRepository
import info.adamdziedzic.pillstack.domain.port.out.UserRepository
import java.time.Instant
import java.time.LocalTime
import java.util.UUID

class MagicLinkService(
    private val userRepository: UserRepository,
    private val magicLinkTokenRepository: MagicLinkTokenRepository,
    private val timeSlotConfigurationRepository: TimeSlotConfigurationRepository,
    private val sendMagicLinkEmailPort: SendMagicLinkEmailPort,
    private val appBaseUrl: String = ""
) : GenerateMagicLinkUseCase, ValidateMagicLinkUseCase {

    companion object {
        private const val TOKEN_TTL_MINUTES = 15L
    }

    override fun generateLink(email: String) {
        val user = userRepository.findByEmail(email) ?: run {
            val newUser = userRepository.save(AppUser(id = UserId.random(), email = email))
            timeSlotConfigurationRepository.save(
                TimeSlotConfiguration(
                    userId = newUser.id,
                    morningTime = LocalTime.of(8, 0),
                    eveningTime = LocalTime.of(20, 0)
                )
            )
            newUser
        }

        val token = MagicLinkToken(
            userId = user.id,
            expiresAt = Instant.now().plusSeconds(TOKEN_TTL_MINUTES * 60)
        )
        magicLinkTokenRepository.save(token)

        val verifyUrl = "${appBaseUrl}/auth/verify?token=${token.token}"

        sendMagicLinkEmailPort.sendMagicLink(
            to = email,
            verifyUrl = verifyUrl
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
