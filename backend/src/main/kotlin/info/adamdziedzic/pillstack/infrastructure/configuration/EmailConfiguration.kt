package info.adamdziedzic.pillstack.infrastructure.configuration

import com.sendgrid.SendGrid
import info.adamdziedzic.pillstack.domain.port.out.SendEmailPort
import info.adamdziedzic.pillstack.infrastructure.adapter.email.ConsoleEmailAdapter
import info.adamdziedzic.pillstack.infrastructure.adapter.email.SendGridEmailAdapter
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@ConfigurationProperties(prefix = "pillstack.sendgrid")
data class SendGridProperties(
    val apiKey: String = "",
    val fromEmail: String = ""
)

@Configuration
@EnableConfigurationProperties(SendGridProperties::class)
class EmailConfiguration {

    @Bean
    @ConditionalOnProperty("pillstack.sendgrid.api-key")
    fun sendGrid(properties: SendGridProperties): SendGrid {
        return SendGrid(properties.apiKey)
    }

    @Bean
    @ConditionalOnProperty("pillstack.sendgrid.api-key")
    fun sendGridEmailAdapter(sendGrid: SendGrid, properties: SendGridProperties): SendGridEmailAdapter {
        return SendGridEmailAdapter(sendGrid, properties.fromEmail)
    }

    @Bean
    @ConditionalOnMissingBean(SendEmailPort::class)
    fun consoleEmailAdapter(): ConsoleEmailAdapter {
        return ConsoleEmailAdapter()
    }
}
