package info.adamdziedzic.pillstack.domain.port.`in`

import info.adamdziedzic.pillstack.domain.model.Dosage
import info.adamdziedzic.pillstack.domain.model.Medication
import info.adamdziedzic.pillstack.domain.model.MedicationId
import info.adamdziedzic.pillstack.domain.model.UserId

data class UpdateMedicationCommand(
    val userId: UserId,
    val medicationId: MedicationId,
    val name: String,
    val stock: Int,
    val dosageSchedule: Map<String, Dosage> = emptyMap(),
    val dose: String? = null,
    val packageSize: Int? = null
)

interface UpdateMedicationUseCase {
    fun updateMedication(command: UpdateMedicationCommand): Medication
}
