package info.adamdziedzic.pillstack.infrastructure.adapter.web

import info.adamdziedzic.pillstack.application.InvalidTokenException
import info.adamdziedzic.pillstack.domain.port.`in`.GenerateMagicLinkUseCase
import info.adamdziedzic.pillstack.domain.port.`in`.ValidateMagicLinkUseCase
import info.adamdziedzic.pillstack.domain.port.out.UserRepository
import info.adamdziedzic.pillstack.infrastructure.adapter.email.EmailSendingException
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.web.authentication.RememberMeServices
import org.springframework.security.web.context.HttpSessionSecurityContextRepository
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import java.security.Principal

@RestController
@RequestMapping("/api/auth")
class AuthController(
    private val generateMagicLinkUseCase: GenerateMagicLinkUseCase,
    private val validateMagicLinkUseCase: ValidateMagicLinkUseCase,
    private val userRepository: UserRepository,
    private val rememberMeServices: RememberMeServices
) {

    @PostMapping("/login")
    fun login(@Valid @RequestBody request: LoginRequest): ResponseEntity<Map<String, String>> {
        generateMagicLinkUseCase.generateLink(request.email)
        return ResponseEntity.ok(mapOf("message" to "Link logowania został wysłany"))
    }

    @GetMapping("/verify")
    fun verify(
        @RequestParam token: String,
        request: HttpServletRequest,
        response: HttpServletResponse
    ): ResponseEntity<Map<String, String>> {
        val userId = validateMagicLinkUseCase.validateToken(token)

        val authentication = UsernamePasswordAuthenticationToken(
            userId.value.toString(),
            userId.value.toString(),
            listOf(SimpleGrantedAuthority("ROLE_USER"))
        )
        val securityContext = SecurityContextHolder.createEmptyContext()
        securityContext.authentication = authentication
        SecurityContextHolder.setContext(securityContext)

        val session = request.getSession(true)
        session.setAttribute(
            HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
            securityContext
        )
        rememberMeServices.loginSuccess(request, response, authentication)

        return ResponseEntity.ok(mapOf("userId" to userId.value.toString()))
    }

    @GetMapping("/me")
    fun me(principal: Principal): ResponseEntity<Map<String, String>> {
        return ResponseEntity.ok(mapOf("userId" to principal.name))
    }

    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    @ExceptionHandler(InvalidTokenException::class)
    fun handleInvalidToken(ex: InvalidTokenException): Map<String, String> {
        return mapOf("error" to (ex.message ?: "Nieprawidłowy token"))
    }

    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    @ExceptionHandler(EmailSendingException::class)
    fun handleEmailSendingError(ex: EmailSendingException): Map<String, String> {
        return mapOf("error" to "Nie udało się wysłać emaila. Spróbuj ponownie później.")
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
