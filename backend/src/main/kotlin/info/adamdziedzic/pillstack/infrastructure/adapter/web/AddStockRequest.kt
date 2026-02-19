package info.adamdziedzic.pillstack.infrastructure.adapter.web

import com.fasterxml.jackson.annotation.JsonCreator
import com.fasterxml.jackson.annotation.JsonProperty
import jakarta.validation.constraints.Min

data class AddStockRequest @JsonCreator constructor(
    @field:Min(1, message = "amount must be at least 1")
    @param:JsonProperty("amount")
    val amount: Int
)
