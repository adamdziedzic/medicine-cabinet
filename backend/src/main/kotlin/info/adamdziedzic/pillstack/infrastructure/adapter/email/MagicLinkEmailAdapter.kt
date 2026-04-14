package info.adamdziedzic.pillstack.infrastructure.adapter.email

import info.adamdziedzic.pillstack.domain.port.out.SendEmailPort
import info.adamdziedzic.pillstack.domain.port.out.SendMagicLinkEmailPort

class MagicLinkEmailAdapter(
    private val sendEmailPort: SendEmailPort
) : SendMagicLinkEmailPort {

    override fun sendMagicLink(to: String, verifyUrl: String) {
        sendEmailPort.send(
            to = to,
            subject = "PillStack — link logowania",
            body = MagicLinkEmailTemplate.html(verifyUrl)
        )
    }
}
