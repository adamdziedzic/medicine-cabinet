package info.adamdziedzic.pillstack.infrastructure.adapter.web

import info.adamdziedzic.pillstack.PillStackWebTestApplication
import info.adamdziedzic.pillstack.application.InvalidTokenException
import info.adamdziedzic.pillstack.domain.model.UserId
import info.adamdziedzic.pillstack.domain.port.`in`.GenerateMagicLinkUseCase
import info.adamdziedzic.pillstack.domain.port.`in`.ValidateMagicLinkUseCase
import info.adamdziedzic.pillstack.domain.port.out.UserRepository
import info.adamdziedzic.pillstack.infrastructure.adapter.email.EmailSendingException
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
import java.util.UUID

private const val TEST_USER_ID = "00000000-0000-0000-0000-000000000001"

@WebMvcTest(AuthController::class)
@ContextConfiguration(classes = [PillStackWebTestApplication::class])
class AuthControllerTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @MockitoBean
    private lateinit var generateMagicLinkUseCase: GenerateMagicLinkUseCase

    @MockitoBean
    private lateinit var validateMagicLinkUseCase: ValidateMagicLinkUseCase

    @MockitoBean
    private lateinit var userRepository: UserRepository

    @MockitoBean
    private lateinit var rememberMeServices: RememberMeServices

    @Test
    @WithMockUser
    fun `should accept login request and generate magic link`() {
        mockMvc.perform(
            post("/api/auth/login").with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"email":"test@example.com"}""")
        ).andExpect(status().isOk())
        verify(generateMagicLinkUseCase).generateLink("test@example.com")
    }

    @Test
    @WithMockUser
    fun `should reject login with blank email`() {
        mockMvc.perform(
            post("/api/auth/login").with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"email":""}""")
        ).andExpect(status().isBadRequest())
    }

    @Test
    @WithMockUser
    fun `should verify valid token and return userId`() {
        val userId = UserId.random()
        val token = UUID.randomUUID().toString()
        whenever(validateMagicLinkUseCase.validateToken(token)).thenReturn(userId)

        mockMvc.perform(get("/api/auth/verify").param("token", token))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.userId").value(userId.value.toString()))
        verify(rememberMeServices).loginSuccess(any(), any(), any())
    }

    @Test
    @WithMockUser
    fun `should return 401 for invalid token`() {
        val token = UUID.randomUUID().toString()
        whenever(validateMagicLinkUseCase.validateToken(token)).thenThrow(InvalidTokenException("Token nie istnieje"))

        mockMvc.perform(get("/api/auth/verify").param("token", token))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.error").value("Token nie istnieje"))
    }

    @Test
    @WithMockUser
    fun `should return 400 when token param is missing`() {
        mockMvc.perform(get("/api/auth/verify"))
            .andExpect(status().isBadRequest())
    }

    @Test
    @WithMockUser(username = TEST_USER_ID)
    fun `should return current user info from me endpoint`() {
        mockMvc.perform(get("/api/auth/me"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.userId").value(TEST_USER_ID))
    }

    @Test
    @WithMockUser
    fun `should return 503 when email sending fails`() {
        whenever(generateMagicLinkUseCase.generateLink(any()))
            .thenThrow(EmailSendingException("SendGrid error"))

        mockMvc.perform(
            post("/api/auth/login").with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"email":"test@example.com"}""")
        ).andExpect(status().isServiceUnavailable())
            .andExpect(jsonPath("$.error").value("Nie udało się wysłać emaila. Spróbuj ponownie później."))
    }
}
