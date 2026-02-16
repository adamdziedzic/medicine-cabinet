package info.adamdziedzic.pillstack.infrastructure.adapter.web

import info.adamdziedzic.pillstack.domain.model.Medication

data class MedicationResponse(
    val id: String,
    val name: String,
    val stock: Int
) {
    companion object {
        fun fromDomain(medication: Medication): MedicationResponse {
            return MedicationResponse(
                id = medication.id.value.toString(),
                name = medication.name,
                stock = medication.stock
            )
        }
    }
}
