package info.adamdziedzic.pillstack.infrastructure.adapter.persistence

import info.adamdziedzic.pillstack.domain.model.MagicLinkToken
import info.adamdziedzic.pillstack.domain.model.UserId

fun MagicLinkToken.toEntity(): MagicLinkTokenEntity {
    return MagicLinkTokenEntity(
        token = this.token,
        userId = this.userId.value,
        expiresAt = this.expiresAt
    )
}

fun MagicLinkTokenEntity.toDomain(): MagicLinkToken {
    return MagicLinkToken(
        token = this.token,
        userId = UserId(this.userId),
        expiresAt = this.expiresAt
    )
}
