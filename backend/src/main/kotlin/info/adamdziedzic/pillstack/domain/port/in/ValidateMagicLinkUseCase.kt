package info.adamdziedzic.pillstack.domain.port.`in`

import info.adamdziedzic.pillstack.domain.model.UserId

interface ValidateMagicLinkUseCase {
    fun validateToken(token: String): UserId
}
