package info.adamdziedzic.pillstack.infrastructure.adapter.web

import info.adamdziedzic.pillstack.domain.model.Medication

data class DosageSlotResponse(
    val quantity: Int
)

data class MedicationResponse(
    val id: String,
    val name: String,
    val stock: Int,
    val dosageSchedule: Map<String, DosageSlotResponse> = emptyMap(),
    val dose: String? = null,
    val packageSize: Int? = null,
    val daysRemaining: Int? = null
) {
    companion object {
        fun fromDomain(medication: Medication): MedicationResponse {
            return MedicationResponse(
                id = medication.id.value.toString(),
                name = medication.name,
                stock = medication.stock,
                dosageSchedule = medication.dosageSchedule.map { (slotName, dosage) ->
                    slotName to DosageSlotResponse(quantity = dosage.quantity)
                }.toMap(),
                dose = medication.dose,
                packageSize = medication.packageSize,
                daysRemaining = if (medication.calculateDailyConsumption() == 0) {
                    null
                } else {
                    medication.calculateDaysRemaining()
                }
            )
        }
    }
}
