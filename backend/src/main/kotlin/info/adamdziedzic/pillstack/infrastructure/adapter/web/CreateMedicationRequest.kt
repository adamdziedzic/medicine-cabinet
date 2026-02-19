package info.adamdziedzic.pillstack.infrastructure.adapter.web

import com.fasterxml.jackson.annotation.JsonCreator
import com.fasterxml.jackson.annotation.JsonProperty
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank

data class DosageSlotRequest @JsonCreator constructor(
    @param:JsonProperty("hour")
    val hour: Int,
    @param:JsonProperty("quantity")
    val quantity: Int
)

data class CreateMedicationRequest @JsonCreator constructor(
    @field:NotBlank(message = "name must not be blank")
    @param:JsonProperty("name")
    val name: String,
    @field:Min(0, message = "stock must be greater or equal to 0")
    @param:JsonProperty("stock")
    val stock: Int,
    @field:JsonProperty("dosageSchedule")
    @param:JsonProperty("dosageSchedule")
    val dosageSchedule: Map<String, DosageSlotRequest>? = null
)
