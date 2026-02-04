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
    val dosageScheduleData = this.dosageSchedule.map { (timeSlot, dosage) ->
        mapOf(
            "timeSlotName" to timeSlot.name,
            "timeSlotHour" to timeSlot.hour,
            "dosageQuantity" to dosage.quantity
        )
    }
    
    val dosageScheduleJson = objectMapper.writeValueAsString(dosageScheduleData)
    
    return MedicationEntity(
        id = this.id.value,
        userId = this.userId.value,
        name = this.name,
        stock = this.stock,
        dosageScheduleJson = dosageScheduleJson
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
        val timeSlotName = entry["timeSlotName"] as String
        val timeSlotHour = entry["timeSlotHour"] as Int
        val dosageQuantity = entry["dosageQuantity"] as Int
        
        TimeSlot(timeSlotName, timeSlotHour) to Dosage(dosageQuantity)
    }
    
    return Medication(
        id = MedicationId(this.id),
        userId = UserId(this.userId),
        name = this.name,
        stock = this.stock,
        dosageSchedule = dosageSchedule
    )
}
