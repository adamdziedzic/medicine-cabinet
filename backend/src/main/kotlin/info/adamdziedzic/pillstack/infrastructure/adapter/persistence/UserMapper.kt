package info.adamdziedzic.pillstack.infrastructure.adapter.persistence

import info.adamdziedzic.pillstack.domain.model.AppUser
import info.adamdziedzic.pillstack.domain.model.UserId

fun AppUser.toEntity(): UserEntity {
    return UserEntity(
        id = this.id.value,
        email = this.email
    )
}

fun UserEntity.toDomain(): AppUser {
    return AppUser(
        id = UserId(this.id),
        email = this.email
    )
}
