package info.adamdziedzic.pillstack.infrastructure.adapter.web

import info.adamdziedzic.pillstack.domain.model.Medication

data class DosageSlotResponse(
    val hour: Int,
    val quantity: Int
)

data class MedicationResponse(
    val id: String,
    val name: String,
    val stock: Int,
    val dosageSchedule: Map<String, DosageSlotResponse> = emptyMap()
) {
    companion object {
        fun fromDomain(medication: Medication): MedicationResponse {
            return MedicationResponse(
                id = medication.id.value.toString(),
                name = medication.name,
                stock = medication.stock,
                dosageSchedule = medication.dosageSchedule.map { (slot, dosage) ->
                    slot.name to DosageSlotResponse(hour = slot.hour, quantity = dosage.quantity)
                }.toMap()
            )
        }
    }
}
