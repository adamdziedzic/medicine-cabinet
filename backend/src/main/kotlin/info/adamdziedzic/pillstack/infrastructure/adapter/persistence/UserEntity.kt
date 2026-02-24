package info.adamdziedzic.pillstack.infrastructure.adapter.persistence

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.util.UUID

@Entity
@Table(name = "app_users")
class UserEntity(
    @Id
    var id: UUID,

    @Column(nullable = false, unique = true)
    var email: String
) {
    protected constructor() : this(UUID.randomUUID(), "")
}
