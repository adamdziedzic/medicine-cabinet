package info.adamdziedzic.pillstack.infrastructure.adapter.persistence

import com.fasterxml.jackson.core.type.TypeReference
import com.fasterxml.jackson.databind.ObjectMapper
import info.adamdziedzic.pillstack.domain.model.*

/**
 * Mapper functions to convert between domain models and JPA entities.
 */
private val objectMapper = ObjectMapper()

/**
 * Converts a domain Medication to a MedicationEntity.
 */
fun Medication.toEntity(): MedicationEntity {
    val dosageScheduleData = this.dosageSchedule.map { (slotName, dosage) ->
        mapOf(
            "slotName" to slotName,
            "quantity" to dosage.quantity
        )
    }
    
    val dosageScheduleJson = objectMapper.writeValueAsString(dosageScheduleData)
    
    return MedicationEntity(
        id = this.id.value,
        userId = this.userId.value,
        name = this.name,
        stock = this.stock,
        dosageScheduleJson = dosageScheduleJson,
        dose = this.dose,
        packageSize = this.packageSize
    )
}

/**
 * Converts a MedicationEntity to a domain Medication.
 */
fun MedicationEntity.toDomain(): Medication {
    val dosageScheduleData: List<Map<String, Any>> = objectMapper.readValue(
        this.dosageScheduleJson,
        object : TypeReference<List<Map<String, Any>>>() {}
    )
    
    val dosageSchedule = dosageScheduleData.associate { entry ->
        val slotName = entry["slotName"] as String
        val quantity = entry["quantity"] as Int
        
        slotName to Dosage(quantity)
    }
    
    return Medication(
        id = MedicationId(this.id),
        userId = UserId(this.userId),
        name = this.name,
        stock = this.stock,
        dosageSchedule = dosageSchedule,
        dose = this.dose,
        packageSize = this.packageSize
    )
}
