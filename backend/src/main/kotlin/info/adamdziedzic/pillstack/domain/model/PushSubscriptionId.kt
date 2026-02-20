package info.adamdziedzic.pillstack.domain.model

import java.util.UUID

data class PushSubscriptionId(val value: UUID) {
    companion object {
        fun random(): PushSubscriptionId = PushSubscriptionId(UUID.randomUUID())
        fun fromString(uuidString: String): PushSubscriptionId = PushSubscriptionId(UUID.fromString(uuidString))
    }
}
