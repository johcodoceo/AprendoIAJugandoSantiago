package cl.triskeledu.aprendoia.domain

/** Lógica de validaciones desacoplada de Compose y de la base de datos. */
data class PlayerDraft(
    val name: String,
    val alias: String,
    val password: String,
    val avatarId: Int
)

data class PlayerEdit(val name: String, val alias: String, val avatarId: Int)

data class FormErrors(
    val name: String? = null,
    val alias: String? = null,
    val password: String? = null,
    val avatar: String? = null,
    val general: String? = null
) {
    val isValid: Boolean get() = name == null && alias == null && password == null && avatar == null && general == null
}

object PlayerValidator {
    private val validAlias = Regex("^[A-Za-z0-9_]{3,20}$")
    private val reserved = setOf("admin", "gencont")

    fun registration(data: PlayerDraft): FormErrors {
        val common = profile(data.name, data.alias, data.avatarId)
        return common.copy(password = if (data.password.length < 6) "Usa al menos 6 caracteres." else null)
    }

    fun editing(data: PlayerEdit): FormErrors = profile(data.name, data.alias, data.avatarId)

    private fun profile(name: String, alias: String, avatarId: Int): FormErrors {
        val cleanedName = name.trim()
        val cleanedAlias = alias.trim()
        return FormErrors(
            name = if (cleanedName.length !in 2..40) "El nombre debe tener entre 2 y 40 caracteres." else null,
            alias = when {
                !validAlias.matches(cleanedAlias) -> "3 a 20 caracteres: letras, números o _."
                cleanedAlias.lowercase() in reserved -> "Ese alias está reservado."
                else -> null
            },
            avatar = if (avatarId !in 0..3) "Selecciona un avatar." else null
        )
    }
}
