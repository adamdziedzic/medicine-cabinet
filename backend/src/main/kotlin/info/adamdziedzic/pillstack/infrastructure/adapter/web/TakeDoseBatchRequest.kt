package info.adamdziedzic.pillstack.infrastructure.adapter.web

import com.fasterxml.jackson.annotation.JsonCreator
import com.fasterxml.jackson.annotation.JsonProperty
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank

data class TakeDoseBatchRequest @JsonCreator constructor(
    @field:NotBlank(message = "slotName must not be blank")
    @param:JsonProperty("slotName")
    val slotName: String,
    @field:Min(0, message = "hour must be between 0 and 23")
    @field:Max(23, message = "hour must be between 0 and 23")
    @param:JsonProperty("hour")
    val hour: Int
)
