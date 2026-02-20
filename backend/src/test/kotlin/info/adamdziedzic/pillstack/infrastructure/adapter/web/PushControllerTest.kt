package info.adamdziedzic.pillstack.infrastructure.adapter.web

import info.adamdziedzic.pillstack.PillStackWebTestApplication
import info.adamdziedzic.pillstack.domain.model.PushSubscription
import info.adamdziedzic.pillstack.domain.model.PushSubscriptionId
import info.adamdziedzic.pillstack.domain.model.UserId
import info.adamdziedzic.pillstack.domain.port.`in`.SubscribePushUseCase
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.http.MediaType
import org.springframework.security.test.context.support.WithMockUser
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf
import org.springframework.test.context.ContextConfiguration
import org.springframework.test.context.TestPropertySource
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import java.time.Instant

@WebMvcTest(PushController::class)
@ContextConfiguration(classes = [PillStackWebTestApplication::class])
@TestPropertySource(properties = ["pillstack.vapid.public-key=BTestPublicKey123"])
class PushControllerTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @MockitoBean
    private lateinit var subscribePushUseCase: SubscribePushUseCase

    @Test
    @WithMockUser
    fun `should subscribe to push notifications`() {
        whenever(subscribePushUseCase.subscribe(any())).thenReturn(
            aSubscription()
        )

        mockMvc.perform(
            post("/api/push/subscribe")
                .with(csrf())
                .header("X-User-Id", "00000000-0000-0000-0000-000000000001")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"endpoint":"https://fcm.googleapis.com/test","p256dh":"BNcRd...","auth":"tBHI..."}""")
        )
            .andExpect(status().isCreated())

        verify(subscribePushUseCase).subscribe(any())
    }

    @Test
    @WithMockUser
    fun `should reject subscribe request with missing fields`() {
        mockMvc.perform(
            post("/api/push/subscribe")
                .with(csrf())
                .header("X-User-Id", "00000000-0000-0000-0000-000000000001")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"endpoint":""}""")
        )
            .andExpect(status().isBadRequest())
    }

    @Test
    @WithMockUser
    fun `should return VAPID public key`() {
        mockMvc.perform(get("/api/push/vapid-key"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.publicKey").value("BTestPublicKey123"))
    }

    private fun aSubscription() = PushSubscription(
        id = PushSubscriptionId.random(),
        userId = UserId.random(),
        endpoint = "https://fcm.googleapis.com/test",
        p256dh = "BNcRd...",
        auth = "tBHI...",
        createdAt = Instant.now()
    )
}
