package info.adamdziedzic.pillstack.infrastructure.adapter.web

import info.adamdziedzic.pillstack.domain.model.UserId
import info.adamdziedzic.pillstack.domain.port.`in`.GetSlotsUseCase
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
@RequestMapping("/api/slots")
class SlotController(
    private val getSlotsUseCase: GetSlotsUseCase
) {

    @GetMapping
    fun getSlots(@RequestHeader("X-User-Id") userId: UUID): ResponseEntity<Map<String, String>> {
        val config = getSlotsUseCase.getSlots(UserId(userId))
            ?: return ResponseEntity.notFound().build()

        return ResponseEntity.ok(mapOf(
            "Morning" to config.morningTime.toString(),
            "Evening" to config.eveningTime.toString()
        ))
    }
}
