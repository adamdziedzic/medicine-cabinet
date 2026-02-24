package info.adamdziedzic.pillstack.infrastructure.adapter.persistence

import info.adamdziedzic.pillstack.domain.model.AppUser
import info.adamdziedzic.pillstack.domain.model.UserId
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import org.springframework.context.annotation.Import
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.context.ContextConfiguration

@DataJpaTest
@ActiveProfiles("test")
@ContextConfiguration(classes = [info.adamdziedzic.pillstack.PillStackTestApplication::class])
@Import(UserPersistenceAdapter::class)
class UserPersistenceAdapterTest {

    @Autowired
    private lateinit var adapter: UserPersistenceAdapter

    private fun anUser(
        email: String = "test@example.com"
    ) = AppUser(UserId.random(), email)

    @Test
    fun `should save and find user by email`() {
        val user = anUser()

        adapter.save(user)
        val found = adapter.findByEmail("test@example.com")

        assertThat(found).isEqualTo(user)
    }

    @Test
    fun `should return null when user not found by email`() {
        assertThat(adapter.findByEmail("nonexistent@example.com")).isNull()
    }

    @Test
    fun `should save and retrieve user with correct fields`() {
        val user = anUser(email = "adam@pillstack.pl")

        val saved = adapter.save(user)

        assertThat(saved.id).isEqualTo(user.id)
        assertThat(saved.email).isEqualTo("adam@pillstack.pl")
    }
}
