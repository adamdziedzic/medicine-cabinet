package info.adamdziedzic.pillstack.domain.port.out

interface SendMagicLinkEmailPort {
    fun sendMagicLink(to: String, verifyUrl: String)
}
