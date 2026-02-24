package info.adamdziedzic.pillstack.infrastructure.adapter.web

import info.adamdziedzic.pillstack.domain.model.UserId
import info.adamdziedzic.pillstack.domain.port.`in`.SubscribePushCommand
import info.adamdziedzic.pillstack.domain.port.`in`.SubscribePushUseCase
import jakarta.validation.Valid
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.security.Principal

@RestController
@RequestMapping("/api/push")
class PushController(
    private val subscribePushUseCase: SubscribePushUseCase,
    @Value("\${pillstack.vapid.public-key:}") private val vapidPublicKey: String
) {

    @PostMapping("/subscribe")
    fun subscribe(
        principal: Principal,
        @Valid @RequestBody request: PushSubscriptionRequest
    ): ResponseEntity<Void> {
        val userId = UserId.fromString(principal.name)
        subscribePushUseCase.subscribe(
            SubscribePushCommand(
                userId = userId,
                endpoint = request.endpoint,
                p256dh = request.p256dh,
                auth = request.auth
            )
        )
        return ResponseEntity.status(HttpStatus.CREATED).build()
    }

    @GetMapping("/vapid-key")
    fun getVapidKey(): ResponseEntity<Map<String, String>> {
        return ResponseEntity.ok(mapOf("publicKey" to vapidPublicKey))
    }
}
