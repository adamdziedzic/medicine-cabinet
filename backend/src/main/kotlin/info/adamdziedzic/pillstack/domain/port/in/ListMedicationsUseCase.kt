package info.adamdziedzic.pillstack.domain.port.`in`

import info.adamdziedzic.pillstack.domain.model.Medication
import info.adamdziedzic.pillstack.domain.model.UserId

interface ListMedicationsUseCase {
    fun listMedications(userId: UserId): List<Medication>
}
