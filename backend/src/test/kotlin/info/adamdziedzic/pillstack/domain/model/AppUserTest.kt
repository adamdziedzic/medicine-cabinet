package info.adamdziedzic.pillstack.domain.model

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class AppUserTest {

    @Test
    fun `should create user with email and id`() {
        val user = AppUser(id = UserId.random(), email = "test@example.com")

        assertThat(user.email).isEqualTo("test@example.com")
        assertThat(user.id.value).isNotNull()
    }

    @Test
    fun `should reject blank email`() {
        assertThrows<IllegalArgumentException> {
            AppUser(id = UserId.random(), email = "")
        }
    }

    @Test
    fun `should reject email without at sign`() {
        assertThrows<IllegalArgumentException> {
            AppUser(id = UserId.random(), email = "invalid-email")
        }
    }
}
