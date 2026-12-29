package info.adamdziedzic.pillstack.infrastructure.adapter.web

import com.fasterxml.jackson.annotation.JsonCreator
import com.fasterxml.jackson.annotation.JsonProperty
import jakarta.validation.constraints.NotBlank

data class LoginRequest @JsonCreator constructor(
    @field:NotBlank(message = "password cannot be blank")
    @param:JsonProperty("password")
    @field:JsonProperty("password")
    val password: String
)
