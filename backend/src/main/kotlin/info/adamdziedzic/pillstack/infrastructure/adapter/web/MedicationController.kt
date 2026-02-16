package info.adamdziedzic.pillstack.infrastructure.adapter.web

import info.adamdziedzic.pillstack.domain.model.UserId
import info.adamdziedzic.pillstack.domain.port.`in`.ListMedicationsUseCase
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
@RequestMapping("/api/medications")
class MedicationController(
    private val listMedicationsUseCase: ListMedicationsUseCase
) {

    @GetMapping
    fun getMedications(@RequestHeader("X-User-Id") userId: UUID): List<MedicationResponse> {
        return listMedicationsUseCase.listMedications(UserId(userId))
            .map { MedicationResponse.fromDomain(it) }
    }
}
