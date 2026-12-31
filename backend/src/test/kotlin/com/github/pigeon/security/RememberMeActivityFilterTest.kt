package com.github.pigeon.security

import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Test
import org.springframework.mock.web.MockHttpServletRequest
import org.springframework.mock.web.MockHttpServletResponse
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.Authentication
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.web.authentication.RememberMeServices
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset

class RememberMeActivityFilterTest {

    private val now = Instant.parse("2026-03-01T12:00:00Z")
    private val clock = Clock.fixed(now, ZoneOffset.UTC)
    private val cookiePolicy = RememberMeCookiePolicy(
        "test-key",
        false,
        180 * 24 * 60 * 60,
        clock
    )
    private val rememberMeServices = RecordingRememberMeServices()

    @AfterEach
    fun clearSecurityContext() {
        SecurityContextHolder.clearContext()
    }

    @Test
    fun `should renew remember-me cookie while preserving absolute login time`() {
        val request = MockHttpServletRequest()
        val response = MockHttpServletResponse()
        val startedAt = now.minusSeconds(12 * 24 * 60 * 60).epochSecond
        request.setCookies(cookiePolicy.createAbsoluteExpiryCookie(startedAt))
        val authentication = authenticatedUser()
        SecurityContextHolder.getContext().authentication = authentication

        rememberMeFilter().doFilter(request, response, FilterChain { _, _ -> })

        assertThat(rememberMeServices.successCount).isEqualTo(1)
        assertThat(request.session!!.getAttribute(RememberMeCookiePolicy.SESSION_ATTRIBUTE))
            .isEqualTo(startedAt)
        val refreshedExpiryCookie =
            response.getCookie(RememberMeCookiePolicy.COOKIE_NAME)!!
        assertThat(refreshedExpiryCookie.value)
            .isEqualTo(cookiePolicy.createAbsoluteExpiryCookie(startedAt).value)
        assertThat(refreshedExpiryCookie.maxAge).isEqualTo(198 * 24 * 60 * 60)
        assertThat(refreshedExpiryCookie.isHttpOnly).isTrue()
        assertThat(refreshedExpiryCookie.secure).isFalse()
        assertThat(refreshedExpiryCookie.getAttribute("SameSite")).isEqualTo("Lax")
    }

    @Test
    fun `should expire authentication after the absolute lifetime`() {
        val request = MockHttpServletRequest()
        val response = MockHttpServletResponse()
        val session = request.session!!
        session.setAttribute(
            RememberMeCookiePolicy.SESSION_ATTRIBUTE,
            now.minusSeconds(180 * 24 * 60 * 60 + 1).epochSecond
        )
        SecurityContextHolder.getContext().authentication = authenticatedUser()
        var authenticationDuringRequest: Authentication? = null

        rememberMeFilter().doFilter(request, response, FilterChain { _, _ ->
            authenticationDuringRequest = SecurityContextHolder.getContext().authentication
        })

        assertThat(authenticationDuringRequest).isNull()
        assertThatThrownBy { session.getAttribute(RememberMeCookiePolicy.SESSION_ATTRIBUTE) }
            .isInstanceOf(IllegalStateException::class.java)
        assertThat(rememberMeServices.failCount).isEqualTo(1)
    }

    @Test
    fun `should reject a tampered absolute expiry cookie`() {
        val request = MockHttpServletRequest()
        val response = MockHttpServletResponse()
        val cookie = cookiePolicy.createAbsoluteExpiryCookie(now.epochSecond)
        cookie.value = "${cookie.value}tampered"
        request.setCookies(cookie)
        SecurityContextHolder.getContext().authentication = authenticatedUser()
        var authenticationDuringRequest: Authentication? = null

        rememberMeFilter().doFilter(request, response, FilterChain { _, _ ->
            authenticationDuringRequest = SecurityContextHolder.getContext().authentication
        })

        assertThat(authenticationDuringRequest).isNull()
        assertThat(rememberMeServices.failCount).isEqualTo(1)
    }

    @Test
    fun `should allow a fresh login after expiring an old session`() {
        val request = MockHttpServletRequest()
        val response = MockHttpServletResponse()
        request.session!!.setAttribute(
            RememberMeCookiePolicy.SESSION_ATTRIBUTE,
            now.minusSeconds(180 * 24 * 60 * 60 + 1).epochSecond
        )
        SecurityContextHolder.getContext().authentication = authenticatedUser()

        rememberMeFilter().doFilter(request, response, FilterChain { _, _ ->
            val freshAuthentication = authenticatedUser()
            SecurityContextHolder.getContext().authentication = freshAuthentication
            rememberMeServices.loginSuccess(request, response, freshAuthentication)
        })

        assertThat(rememberMeServices.failCount).isEqualTo(1)
        assertThat(rememberMeServices.successCount).isEqualTo(1)
        assertThat(
            request.getSession(false)?.getAttribute(RememberMeCookiePolicy.SESSION_ATTRIBUTE)
        ).isEqualTo(now.epochSecond)
    }

    private fun rememberMeFilter() = RememberMeActivityFilter(
        rememberMeServices,
        cookiePolicy
    )

    private fun authenticatedUser() = UsernamePasswordAuthenticationToken(
        "user-id",
        "user-id",
        listOf(SimpleGrantedAuthority("ROLE_USER"))
    )

    private class RecordingRememberMeServices : RememberMeServices {
        var successCount = 0
        var failCount = 0

        override fun autoLogin(
            request: HttpServletRequest,
            response: HttpServletResponse
        ): Authentication? = null

        override fun loginFail(request: HttpServletRequest, response: HttpServletResponse) {
            failCount++
        }

        override fun loginSuccess(
            request: HttpServletRequest,
            response: HttpServletResponse,
            successfulAuthentication: Authentication
        ) {
            successCount++
        }
    }
}
