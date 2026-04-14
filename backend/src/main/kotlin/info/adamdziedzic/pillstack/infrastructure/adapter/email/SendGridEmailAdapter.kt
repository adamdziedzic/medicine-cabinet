package info.adamdziedzic.pillstack.infrastructure.adapter.email

import com.sendgrid.Method
import com.sendgrid.Request
import com.sendgrid.SendGrid
import com.sendgrid.helpers.mail.Mail
import com.sendgrid.helpers.mail.objects.Content
import com.sendgrid.helpers.mail.objects.Email
import info.adamdziedzic.pillstack.domain.port.out.SendEmailPort
import org.slf4j.LoggerFactory

class SendGridEmailAdapter(
    private val sendGrid: SendGrid,
    private val fromEmail: String
) : SendEmailPort {

    private val log = LoggerFactory.getLogger(SendGridEmailAdapter::class.java)

    override fun send(to: String, subject: String, body: String) {
        val from = Email(fromEmail, "PillStack")
        val toEmail = Email(to)
        val content = Content("text/html", body)
        val mail = Mail(from, subject, toEmail, content)

        // Add plain text fallback
        mail.addContent(Content("text/plain", stripHtml(body)))

        try {
            val request = Request()
            request.method = Method.POST
            request.endpoint = "mail/send"
            request.body = mail.build()

            val response = sendGrid.api(request)
            if (response.statusCode in 200..299) {
                log.info("Email sent to {} (status: {})", to, response.statusCode)
            } else {
                log.error("SendGrid error: status={}, body={}", response.statusCode, response.body)
                throw EmailSendingException("Nie udało się wysłać emaila (status: ${response.statusCode})")
            }
        } catch (e: EmailSendingException) {
            throw e
        } catch (e: Exception) {
            log.error("Failed to send email to {}", to, e)
            throw EmailSendingException("Nie udało się wysłać emaila: ${e.message}", e)
        }
    }

    private fun stripHtml(html: String): String {
        return html.replace(Regex("<[^>]*>"), "")
            .replace(Regex("\\s+"), " ")
            .trim()
    }
}
