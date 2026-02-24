package info.adamdziedzic.pillstack.infrastructure.adapter.web

import com.fasterxml.jackson.annotation.JsonCreator
import com.fasterxml.jackson.annotation.JsonProperty
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank

data class LoginRequest @JsonCreator constructor(
    @field:NotBlank(message = "email cannot be blank")
    @field:Email(message = "email must be valid")
    @param:JsonProperty("email")
    @field:JsonProperty("email")
    val email: String
)
