package info.adamdziedzic.pillstack.domain.port.out

interface SendEmailPort {
    fun send(to: String, subject: String, body: String)
}
