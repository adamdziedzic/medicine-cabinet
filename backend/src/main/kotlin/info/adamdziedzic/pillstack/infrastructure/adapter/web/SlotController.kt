package info.adamdziedzic.pillstack.infrastructure.adapter.web

import info.adamdziedzic.pillstack.domain.model.UserId
import info.adamdziedzic.pillstack.domain.port.`in`.GetSlotsUseCase
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.security.Principal

@RestController
@RequestMapping("/api/slots")
class SlotController(
    private val getSlotsUseCase: GetSlotsUseCase
) {

    @GetMapping
    fun getSlots(principal: Principal): ResponseEntity<Map<String, String>> {
        val userId = UserId.fromString(principal.name)
        val config = getSlotsUseCase.getSlots(userId)
            ?: return ResponseEntity.notFound().build()

        return ResponseEntity.ok(mapOf(
            "Morning" to config.morningTime.toString(),
            "Evening" to config.eveningTime.toString()
        ))
    }
}
