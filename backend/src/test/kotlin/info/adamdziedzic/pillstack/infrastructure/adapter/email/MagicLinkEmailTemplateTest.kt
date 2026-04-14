package info.adamdziedzic.pillstack.infrastructure.adapter.email

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class MagicLinkEmailTemplateTest {

    private val verifyUrl = "https://app.example.com/auth/verify?token=abc-123"

    @Test
    fun `html should contain verify URL in CTA button`() {
        val html = MagicLinkEmailTemplate.html(verifyUrl)
        assertThat(html).contains("""href="$verifyUrl"""")
    }

    @Test
    fun `html should contain Polish content and brand elements`() {
        val html = MagicLinkEmailTemplate.html(verifyUrl)
        assertThat(html)
            .contains("ZALOGUJ SIĘ")
            .contains("PillStack")
            .contains("#4f46e5")
            .contains("15 minut")
            .contains("lang=\"pl\"")
    }

    @Test
    fun `plainText should contain verify URL and expiry notice`() {
        val text = MagicLinkEmailTemplate.plainText(verifyUrl)
        assertThat(text)
            .contains(verifyUrl)
            .contains("15 minut")
            .contains("PillStack")
    }
}
