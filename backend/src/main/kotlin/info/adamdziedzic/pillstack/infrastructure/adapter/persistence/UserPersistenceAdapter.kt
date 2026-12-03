package info.adamdziedzic.pillstack.infrastructure.adapter.persistence

import info.adamdziedzic.pillstack.domain.model.AppUser
import info.adamdziedzic.pillstack.domain.port.out.UserRepository
import org.springframework.stereotype.Component

@Component
class UserPersistenceAdapter(
    private val springDataRepository: SpringDataUserRepository
) : UserRepository {

    override fun findByEmail(email: String): AppUser? {
        return springDataRepository.findByEmail(email)?.toDomain()
    }

    override fun findAll(): List<AppUser> {
        return springDataRepository.findAll().map { it.toDomain() }
    }

    override fun save(user: AppUser): AppUser {
        val entity = user.toEntity()
        val savedEntity = springDataRepository.save(entity)
        return savedEntity.toDomain()
    }
}
