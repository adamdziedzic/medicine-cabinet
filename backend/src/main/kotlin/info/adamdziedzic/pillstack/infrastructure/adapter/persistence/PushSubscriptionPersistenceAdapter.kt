package info.adamdziedzic.pillstack.infrastructure.adapter.persistence

import info.adamdziedzic.pillstack.domain.model.PushSubscription
import info.adamdziedzic.pillstack.domain.model.UserId
import info.adamdziedzic.pillstack.domain.port.out.PushSubscriptionRepository
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional

@Component
class PushSubscriptionPersistenceAdapter(
    private val springDataRepository: SpringDataPushSubscriptionRepository
) : PushSubscriptionRepository {

    override fun save(subscription: PushSubscription): PushSubscription {
        val entity = subscription.toEntity()
        val savedEntity = springDataRepository.save(entity)
        return savedEntity.toDomain()
    }

    override fun findAllByUserId(userId: UserId): List<PushSubscription> {
        return springDataRepository.findAllByUserId(userId.value)
            .map { it.toDomain() }
    }

    @Transactional
    override fun deleteByEndpoint(endpoint: String) {
        springDataRepository.deleteByEndpoint(endpoint)
    }
}
