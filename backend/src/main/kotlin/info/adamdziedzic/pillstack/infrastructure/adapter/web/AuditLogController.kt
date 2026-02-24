package info.adamdziedzic.pillstack.infrastructure.adapter.web

import info.adamdziedzic.pillstack.domain.model.UserId
import info.adamdziedzic.pillstack.domain.port.`in`.ListEventsUseCase
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.security.Principal

@RestController
@RequestMapping("/api/audit-log")
class AuditLogController(
    private val listEventsUseCase: ListEventsUseCase
) {

    @GetMapping
    fun getAuditLog(principal: Principal): ResponseEntity<List<AuditLogResponse>> {
        val userId = UserId.fromString(principal.name)
        val entries = listEventsUseCase.listEvents(userId)
        return ResponseEntity.ok(entries.map { AuditLogResponse.fromDomain(it) })
    }
}
