package cl.triskeledu.aprendoia.domain

data class PasswordChangeInput(val current: String, val newPassword: String, val confirmation: String)

data class PasswordChangeErrors(
    val current: String? = null,
    val newPassword: String? = null,
    val confirmation: String? = null,
    val general: String? = null
) {
    val isValid: Boolean get() = current == null && newPassword == null && confirmation == null && general == null
}

/** Reglas testeables sin Android ni Compose. */
object PasswordChangeValidator {
    fun validate(input: PasswordChangeInput): PasswordChangeErrors = PasswordChangeErrors(
        current = if (input.current.isBlank()) "Ingresa tu contraseña actual." else null,
        newPassword = when {
            input.newPassword.length < 6 -> "Debe tener al menos 6 caracteres."
            input.current == input.newPassword -> "Elige una contraseña diferente a la anterior."
            else -> null
        },
        confirmation = if (input.confirmation != input.newPassword) "La confirmación no coincide." else null
    )
}
