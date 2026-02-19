package info.adamdziedzic.pillstack.infrastructure.adapter.web

import info.adamdziedzic.pillstack.domain.model.Dosage
import info.adamdziedzic.pillstack.domain.model.TimeSlot
import info.adamdziedzic.pillstack.domain.model.UserId
import info.adamdziedzic.pillstack.domain.port.`in`.CreateMedicationCommand
import info.adamdziedzic.pillstack.domain.port.`in`.CreateMedicationUseCase
import info.adamdziedzic.pillstack.domain.port.`in`.ListMedicationsUseCase
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import org.springframework.http.HttpStatus
import java.util.UUID
import java.net.URI
import java.util.HashMap
import org.springframework.validation.FieldError

@RestController
@RequestMapping("/api/medications")
class MedicationController(
    private val listMedicationsUseCase: ListMedicationsUseCase,
    private val createMedicationUseCase: CreateMedicationUseCase
) {

    @GetMapping
    fun getMedications(@RequestHeader("X-User-Id") userId: UUID): List<MedicationResponse> {
        return listMedicationsUseCase.listMedications(UserId(userId))
            .map { MedicationResponse.fromDomain(it) }
    }

    @PostMapping
    fun createMedication(
        @RequestHeader("X-User-Id") userId: UUID,
        @Valid @RequestBody request: CreateMedicationRequest
    ): ResponseEntity<Void> {
        val dosageSchedule = request.dosageSchedule.orEmpty().map { (slotName, slot) ->
            TimeSlot(slotName, slot.hour) to Dosage(slot.quantity)
        }.toMap()
        val medication = createMedicationUseCase.createMedication(
            CreateMedicationCommand(UserId(userId), request.name, request.stock, dosageSchedule)
        )
        return ResponseEntity.created(URI.create("/api/medications/${medication.id.value}")).build()
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidationExceptions(ex: MethodArgumentNotValidException): Map<String, Map<String, String>> {
        val errors = HashMap<String, String>()
        ex.bindingResult.allErrors.forEach { error ->
            val fieldName = (error as FieldError).field
            val errorMessage = error.defaultMessage ?: "invalid"
            errors[fieldName] = errorMessage
        }
        return mapOf("errors" to errors)
    }
}
