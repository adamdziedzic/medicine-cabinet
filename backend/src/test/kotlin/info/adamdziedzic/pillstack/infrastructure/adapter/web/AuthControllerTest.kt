package info.adamdziedzic.pillstack.infrastructure.adapter.web

import info.adamdziedzic.pillstack.PillStackWebTestApplication
import info.adamdziedzic.pillstack.application.InvalidPasswordException
import info.adamdziedzic.pillstack.application.OwnerPasswordAuthenticator
import info.adamdziedzic.pillstack.domain.model.UserId
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.http.MediaType
import org.springframework.security.test.context.support.WithMockUser
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf
import org.springframework.security.web.authentication.RememberMeServices
import org.springframework.test.context.ContextConfiguration
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

private const val TEST_USER_ID = "00000000-0000-0000-0000-000000000001"

@WebMvcTest(AuthController::class)
@ContextConfiguration(classes = [PillStackWebTestApplication::class])
class AuthControllerTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @MockitoBean
    private lateinit var ownerPasswordAuthenticator: OwnerPasswordAuthenticator

    @MockitoBean
    private lateinit var rememberMeServices: RememberMeServices

    @Test
    @WithMockUser
    fun `should authenticate valid password and set remember-me`() {
        val userId = UserId.random()
        whenever(ownerPasswordAuthenticator.authenticate("secret")).thenReturn(userId)

        mockMvc.perform(
            post("/api/auth/login").with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"password":"secret"}""")
        ).andExpect(status().isOk())
            .andExpect(jsonPath("$.userId").value(userId.value.toString()))
        verify(rememberMeServices).loginSuccess(any(), any(), any())
    }

    @Test
    @WithMockUser
    fun `should return 401 for wrong password`() {
        whenever(ownerPasswordAuthenticator.authenticate(any())).thenThrow(InvalidPasswordException())

        mockMvc.perform(
            post("/api/auth/login").with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"password":"wrong"}""")
        ).andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.error").value("Nieprawidłowe hasło"))
    }

    @Test
    @WithMockUser
    fun `should reject blank password`() {
        mockMvc.perform(
            post("/api/auth/login").with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"password":""}""")
        ).andExpect(status().isBadRequest())
    }

    @Test
    @WithMockUser(username = TEST_USER_ID)
    fun `should return current user info from me endpoint`() {
        mockMvc.perform(get("/api/auth/me"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.userId").value(TEST_USER_ID))
    }
}
