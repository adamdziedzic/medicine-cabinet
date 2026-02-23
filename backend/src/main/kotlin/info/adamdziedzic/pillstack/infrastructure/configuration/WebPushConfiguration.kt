package info.adamdziedzic.pillstack.infrastructure.configuration

import nl.martijndwars.webpush.PushService
import org.bouncycastle.jce.provider.BouncyCastleProvider
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import java.security.Security

@Configuration
class WebPushConfiguration {

    init {
        if (Security.getProvider(BouncyCastleProvider.PROVIDER_NAME) == null) {
            Security.addProvider(BouncyCastleProvider())
        }
    }

    @Bean
    fun pushService(
        @Value("\${pillstack.vapid.public-key:}") publicKey: String,
        @Value("\${pillstack.vapid.private-key:}") privateKey: String
    ): PushService {
        val service = PushService()
        if (publicKey.isNotBlank() && privateKey.isNotBlank()) {
            service.setPublicKey(publicKey)
            service.setPrivateKey(privateKey)
        }
        return service
    }
}
