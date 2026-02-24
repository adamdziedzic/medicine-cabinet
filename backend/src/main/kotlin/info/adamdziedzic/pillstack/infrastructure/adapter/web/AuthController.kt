package info.adamdziedzic.pillstack.infrastructure.adapter.web

import info.adamdziedzic.pillstack.application.InvalidTokenException
import info.adamdziedzic.pillstack.domain.port.`in`.GenerateMagicLinkUseCase
import info.adamdziedzic.pillstack.domain.port.`in`.ValidateMagicLinkUseCase
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/auth")
class AuthController(
    private val generateMagicLinkUseCase: GenerateMagicLinkUseCase,
    private val validateMagicLinkUseCase: ValidateMagicLinkUseCase
) {

    @PostMapping("/login")
    fun login(@Valid @RequestBody request: LoginRequest): ResponseEntity<Map<String, String>> {
        generateMagicLinkUseCase.generateLink(request.email)
        return ResponseEntity.ok(mapOf("message" to "Link logowania został wysłany"))
    }

    @GetMapping("/verify")
    fun verify(@RequestParam token: String): ResponseEntity<Map<String, String>> {
        val userId = validateMagicLinkUseCase.validateToken(token)
        return ResponseEntity.ok(mapOf("userId" to userId.value.toString()))
    }

    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    @ExceptionHandler(InvalidTokenException::class)
    fun handleInvalidToken(ex: InvalidTokenException): Map<String, String> {
        return mapOf("error" to (ex.message ?: "Nieprawidłowy token"))
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidationExceptions(ex: MethodArgumentNotValidException): Map<String, Map<String, String>> {
        val errors = HashMap<String, String>()
        ex.bindingResult.allErrors.forEach { error ->
            val fieldName = (error as org.springframework.validation.FieldError).field
            val errorMessage = error.defaultMessage ?: "invalid"
            errors[fieldName] = errorMessage
        }
        return mapOf("errors" to errors)
    }
}
