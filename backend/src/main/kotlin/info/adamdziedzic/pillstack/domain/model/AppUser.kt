package info.adamdziedzic.pillstack.domain.model

data class AppUser(
    val id: UserId,
    val email: String
) {
    init {
        require(email.isNotBlank()) { "Email cannot be blank" }
        require(email.contains("@")) { "Email must contain @" }
    }
}
