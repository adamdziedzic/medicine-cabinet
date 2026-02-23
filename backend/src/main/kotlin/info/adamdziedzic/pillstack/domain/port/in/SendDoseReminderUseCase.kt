package info.adamdziedzic.pillstack.domain.port.`in`

interface SendDoseReminderUseCase {
    fun sendRemindersForSlot(slotName: String)
}
