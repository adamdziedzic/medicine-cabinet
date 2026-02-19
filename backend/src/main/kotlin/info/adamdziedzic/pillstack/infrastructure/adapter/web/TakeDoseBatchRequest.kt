package info.adamdziedzic.pillstack.infrastructure.adapter.web

import com.fasterxml.jackson.annotation.JsonCreator
import com.fasterxml.jackson.annotation.JsonProperty
import jakarta.validation.constraints.NotBlank

data class TakeDoseBatchRequest @JsonCreator constructor(
    @field:NotBlank(message = "slotName must not be blank")
    @param:JsonProperty("slotName")
    val slotName: String
)
