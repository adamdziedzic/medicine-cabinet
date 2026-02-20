package info.adamdziedzic.pillstack.infrastructure.adapter.persistence

import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface SpringDataPushSubscriptionRepository : JpaRepository<PushSubscriptionEntity, UUID> {
    fun findAllByUserId(userId: UUID): List<PushSubscriptionEntity>
    fun deleteByEndpoint(endpoint: String)
}
