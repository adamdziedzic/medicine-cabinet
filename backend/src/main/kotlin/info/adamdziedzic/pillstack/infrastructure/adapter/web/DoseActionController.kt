package info.adamdziedzic.pillstack.infrastructure.adapter.web

import info.adamdziedzic.pillstack.domain.model.TimeSlot
import info.adamdziedzic.pillstack.domain.model.UserId
import info.adamdziedzic.pillstack.domain.port.`in`.TakeDoseBatchCommand
import info.adamdziedzic.pillstack.domain.port.`in`.TakeDoseBatchUseCase
import info.adamdziedzic.pillstack.domain.port.`in`.SkipDoseBatchCommand
import info.adamdziedzic.pillstack.domain.port.`in`.SkipDoseBatchUseCase
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
@RequestMapping("/api/actions")
class DoseActionController(
    private val takeDoseBatchUseCase: TakeDoseBatchUseCase,
    private val skipDoseBatchUseCase: SkipDoseBatchUseCase
) {

    @PostMapping("/take-batch")
    fun takeDoseBatch(
        @RequestHeader("X-User-Id") userId: UUID,
        @Valid @RequestBody request: TakeDoseBatchRequest
    ): ResponseEntity<List<MedicationResponse>> {
        val medications = takeDoseBatchUseCase.takeDoseBatch(
            TakeDoseBatchCommand(UserId(userId), TimeSlot(request.slotName, request.hour))
        )
        return ResponseEntity.ok(medications.map { MedicationResponse.fromDomain(it) })
    }

    @PostMapping("/skip-batch")
    fun skipDoseBatch(
        @RequestHeader("X-User-Id") userId: UUID,
        @Valid @RequestBody request: TakeDoseBatchRequest
    ): ResponseEntity<List<MedicationResponse>> {
        val medications = skipDoseBatchUseCase.skipDoseBatch(
            SkipDoseBatchCommand(UserId(userId), TimeSlot(request.slotName, request.hour))
        )
        return ResponseEntity.ok(medications.map { MedicationResponse.fromDomain(it) })
    }

    @ResponseStatus(HttpStatus.CONFLICT)
    @ExceptionHandler(IllegalArgumentException::class)
    fun handleInsufficientStock(ex: IllegalArgumentException): Map<String, String> {
        return mapOf("error" to (ex.message ?: "Insufficient stock"))
    }
}
