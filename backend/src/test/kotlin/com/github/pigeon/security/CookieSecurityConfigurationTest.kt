package com.github.pigeon.security

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.InitializingBean
import org.springframework.mock.web.MockHttpServletRequest
import org.springframework.mock.web.MockHttpServletResponse
import org.springframework.mock.web.MockServletContext
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.authority.SimpleGrantedAuthority

class CookieSecurityConfigurationTest {

    private val configuration = WebSecurityConfiguration()

    @Test
    fun `session cookie is secure with SameSite Lax when enabled`() {
        val context = MockServletContext()
        configuration.sessionCookieInitializer(true).onStartup(context)

        val cookie = context.sessionCookieConfig
        assertThat(cookie.isSecure).isTrue()
        assertThat(cookie.isHttpOnly).isTrue()
        assertThat(cookie.getAttribute("SameSite")).isEqualTo("Lax")
    }

    @Test
    fun `remember-me cookie is secure with SameSite Lax when enabled`() {
        val services = configuration.rememberMeServices("test-key", true)
        (services as InitializingBean).afterPropertiesSet()
        val response = MockHttpServletResponse()
        val authentication = UsernamePasswordAuthenticationToken(
            "user-id", "user-id", listOf(SimpleGrantedAuthority("ROLE_USER"))
        )

        services.loginSuccess(MockHttpServletRequest(), response, authentication)

        val cookie = response.getCookie("remember-me")!!
        assertThat(cookie.secure).isTrue()
        assertThat(cookie.getAttribute("SameSite")).isEqualTo("Lax")
        assertThat(cookie.maxAge).isEqualTo(30 * 24 * 60 * 60)
    }
}
