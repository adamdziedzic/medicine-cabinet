package info.adamdziedzic.pillstack.infrastructure.adapter.email

import info.adamdziedzic.pillstack.domain.port.out.SendEmailPort
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.argThat
import org.mockito.kotlin.eq
import org.mockito.kotlin.verify

@ExtendWith(MockitoExtension::class)
class MagicLinkEmailAdapterTest {

    @Mock
    lateinit var sendEmailPort: SendEmailPort

    @Test
    fun `should send HTML email with Polish subject and template content`() {
        val adapter = MagicLinkEmailAdapter(sendEmailPort)

        adapter.sendMagicLink("user@example.com", "https://app.example.com/auth/verify?token=abc")

        verify(sendEmailPort).send(
            eq("user@example.com"),
            eq("PillStack — link logowania"),
            argThat { contains("ZALOGUJ SIĘ") && contains("https://app.example.com/auth/verify?token=abc") }
        )
    }
}
