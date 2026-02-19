package info.adamdziedzic.pillstack.application

class DuplicateMedicationNameException(
    val medicationName: String
) : RuntimeException("Medication with name '$medicationName' already exists for this user")
