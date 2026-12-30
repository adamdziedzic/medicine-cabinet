package info.adamdziedzic.pillstack.infrastructure.adapter.web

import info.adamdziedzic.pillstack.application.DuplicateMedicationNameException
import info.adamdziedzic.pillstack.domain.model.Dosage
import info.adamdziedzic.pillstack.domain.model.MedicationId
import info.adamdziedzic.pillstack.domain.model.UserId
import info.adamdziedzic.pillstack.domain.port.`in`.AddStockCommand
import info.adamdziedzic.pillstack.domain.port.`in`.AddStockUseCase
import info.adamdziedzic.pillstack.domain.port.`in`.CreateMedicationCommand
import info.adamdziedzic.pillstack.domain.port.`in`.CreateMedicationUseCase
import info.adamdziedzic.pillstack.domain.port.`in`.ListMedicationsUseCase
import info.adamdziedzic.pillstack.domain.port.`in`.UpdateMedicationCommand
import info.adamdziedzic.pillstack.domain.port.`in`.UpdateMedicationUseCase
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import org.springframework.http.HttpStatus
import org.springframework.validation.FieldError
import java.net.URI
import java.security.Principal
import java.util.UUID

@RestController
@RequestMapping("/api/medications")
class MedicationController(
    private val listMedicationsUseCase: ListMedicationsUseCase,
    private val createMedicationUseCase: CreateMedicationUseCase,
    private val addStockUseCase: AddStockUseCase,
    private val updateMedicationUseCase: UpdateMedicationUseCase
) {

    @GetMapping
    fun getMedications(principal: Principal): List<MedicationResponse> {
        val userId = UserId.fromString(principal.name)
        return listMedicationsUseCase.listMedications(userId)
            .map { MedicationResponse.fromDomain(it) }
    }

    @PostMapping
    fun createMedication(
        principal: Principal,
        @Valid @RequestBody request: CreateMedicationRequest
    ): ResponseEntity<Void> {
        val userId = UserId.fromString(principal.name)
        val dosageSchedule = request.dosageSchedule.orEmpty().mapValues { (_, quantity) ->
            Dosage(quantity)
        }
        val medication = createMedicationUseCase.createMedication(
            CreateMedicationCommand(userId, request.name, request.stock, dosageSchedule, request.dose, request.packageSize)
        )
        return ResponseEntity.created(URI.create("/api/medications/${medication.id.value}")).build()
    }

    @PutMapping("/{id}")
    fun updateMedication(
        principal: Principal,
        @PathVariable id: UUID,
        @Valid @RequestBody request: UpdateMedicationRequest
    ): ResponseEntity<Void> {
        val userId = UserId.fromString(principal.name)
        val dosageSchedule = request.dosageSchedule.orEmpty().mapValues { (_, quantity) ->
            Dosage(quantity)
        }
        updateMedicationUseCase.updateMedication(
            UpdateMedicationCommand(userId, MedicationId(id), request.name, request.stock, dosageSchedule, request.dose, request.packageSize)
        )
        return ResponseEntity.ok().build()
    }

    @PostMapping("/{id}/stock")
    fun addStock(
        principal: Principal,
        @PathVariable id: UUID,
        @Valid @RequestBody request: AddStockRequest
    ): ResponseEntity<Void> {
        val userId = UserId.fromString(principal.name)
        addStockUseCase.addStock(AddStockCommand(userId, MedicationId(id), request.amount))
        return ResponseEntity.ok().build()
    }

    @ResponseStatus(HttpStatus.CONFLICT)
    @ExceptionHandler(DuplicateMedicationNameException::class)
    fun handleDuplicateName(ex: DuplicateMedicationNameException): Map<String, String> {
        return mapOf("error" to (ex.message ?: "Duplicate medication name"))
    }

    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ExceptionHandler(IllegalArgumentException::class)
    fun handleNotFound(ex: IllegalArgumentException): Map<String, String> {
        return mapOf("error" to (ex.message ?: "Not found"))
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
