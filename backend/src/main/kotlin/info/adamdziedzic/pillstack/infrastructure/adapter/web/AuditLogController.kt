package info.adamdziedzic.pillstack.infrastructure.adapter.web

import info.adamdziedzic.pillstack.domain.model.UserId
import info.adamdziedzic.pillstack.domain.port.`in`.ListEventsUseCase
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
@RequestMapping("/api/audit-log")
class AuditLogController(
    private val listEventsUseCase: ListEventsUseCase
) {

    @GetMapping
    fun getAuditLog(@RequestHeader("X-User-Id") userId: UUID): ResponseEntity<List<AuditLogResponse>> {
        val entries = listEventsUseCase.listEvents(UserId(userId))
        return ResponseEntity.ok(entries.map { AuditLogResponse.fromDomain(it) })
    }
}
