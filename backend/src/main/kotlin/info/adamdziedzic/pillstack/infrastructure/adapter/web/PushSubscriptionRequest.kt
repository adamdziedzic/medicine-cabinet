package info.adamdziedzic.pillstack.infrastructure.adapter.web

import com.fasterxml.jackson.annotation.JsonCreator
import com.fasterxml.jackson.annotation.JsonProperty
import jakarta.validation.constraints.NotBlank

data class PushSubscriptionRequest @JsonCreator constructor(
    @field:NotBlank @param:JsonProperty("endpoint") val endpoint: String,
    @field:NotBlank @param:JsonProperty("p256dh") val p256dh: String,
    @field:NotBlank @param:JsonProperty("auth") val auth: String
)
