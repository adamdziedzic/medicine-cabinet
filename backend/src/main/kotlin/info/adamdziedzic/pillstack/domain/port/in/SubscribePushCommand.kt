package info.adamdziedzic.pillstack.domain.port.`in`

import info.adamdziedzic.pillstack.domain.model.UserId

data class SubscribePushCommand(
    val userId: UserId,
    val endpoint: String,
    val p256dh: String,
    val auth: String
)
