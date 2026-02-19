package info.adamdziedzic.pillstack.infrastructure.configuration

import info.adamdziedzic.pillstack.domain.model.Dosage
import info.adamdziedzic.pillstack.domain.model.TimeSlotConfiguration
import info.adamdziedzic.pillstack.domain.model.UserId
import info.adamdziedzic.pillstack.domain.port.`in`.CreateMedicationCommand
import info.adamdziedzic.pillstack.domain.port.`in`.CreateMedicationUseCase
import info.adamdziedzic.pillstack.domain.port.`in`.ListMedicationsUseCase
import info.adamdziedzic.pillstack.domain.port.out.TimeSlotConfigurationRepository
import org.slf4j.LoggerFactory
import org.springframework.boot.ApplicationArguments
import org.springframework.boot.ApplicationRunner
import java.time.LocalTime
import java.util.UUID

class PillStackDataSeeder(
    private val createMedicationUseCase: CreateMedicationUseCase,
    private val listMedicationsUseCase: ListMedicationsUseCase,
    private val timeSlotConfigurationRepository: TimeSlotConfigurationRepository
) : ApplicationRunner {

    private val log = LoggerFactory.getLogger(PillStackDataSeeder::class.java)

    override fun run(args: ApplicationArguments) {
        val userId = UserId(UUID.fromString(DEFAULT_USER_ID))

        seedTimeSlotConfiguration(userId)
        seedMedications(userId)
    }

    private fun seedTimeSlotConfiguration(userId: UserId) {
        if (timeSlotConfigurationRepository.findByUserId(userId) != null) {
            log.info("Time slot configuration already exists for default user, skipping")
            return
        }

        val config = TimeSlotConfiguration(
            userId = userId,
            morningTime = LocalTime.of(8, 0),
            eveningTime = LocalTime.of(20, 0)
        )
        timeSlotConfigurationRepository.save(config)
        log.info("Seeded time slot configuration for default user (Morning=08:00, Evening=20:00)")
    }

    private fun seedMedications(userId: UserId) {
        if (listMedicationsUseCase.listMedications(userId).isNotEmpty()) {
            log.info("Medications already exist for default user, skipping seed data")
            return
        }

        val medications = listOf(
            CreateMedicationCommand(userId, "Aspirin", 30, mapOf("Morning" to Dosage(1))),
            CreateMedicationCommand(userId, "Ibuprofen", 15, mapOf("Morning" to Dosage(2), "Evening" to Dosage(1))),
            CreateMedicationCommand(userId, "Vitamin D", 60, mapOf("Morning" to Dosage(1))),
            CreateMedicationCommand(userId, "Metformin", 0, mapOf("Morning" to Dosage(1), "Evening" to Dosage(1)))
        )

        medications.forEach { createMedicationUseCase.createMedication(it) }
        log.info("Seeded {} medications for default user", medications.size)
    }

    companion object {
        const val DEFAULT_USER_ID = "00000000-0000-0000-0000-000000000001"
    }
}
