package info.adamdziedzic.pillstack.domain.port.out

import info.adamdziedzic.pillstack.domain.model.AppUser

interface UserRepository {
    fun findByEmail(email: String): AppUser?
    fun findAll(): List<AppUser>
    fun save(user: AppUser): AppUser
}
