package info.adamdziedzic.pillstack.domain.port.`in`

import info.adamdziedzic.pillstack.domain.model.Medication

interface SkipDoseBatchUseCase {
    fun skipDoseBatch(command: SkipDoseBatchCommand): List<Medication>
}
