package cl.triskeledu.aprendoia.domain

/** Las validaciones se ejecutan desde el ViewModel, nunca desde los Composable. */
data class PlayerDraft(
    val name: String,
    val alias: String,
    val password: String,
    val avatarId: Int,
    val email: String = "",
    val phone: String = "",
    val address: String = ""
)
/** Campos nullable para conservar los contactos en formularios administrativos anteriores. */
data class PlayerEdit(
    val name: String,
    val alias: String,
    val avatarId: Int,
    val email: String? = null,
    val phone: String? = null,
    val address: String? = null
)
data class FormErrors(
    val name: String? = null,
    val alias: String? = null,
    val password: String? = null,
    val avatar: String? = null,
    val general: String? = null,
    val email: String? = null,
    val phone: String? = null,
    val address: String? = null
) {
    val isValid: Boolean get() = listOf(name, alias, password, avatar, general, email, phone, address).all { it == null }
}

object PlayerValidator {
    private val validAlias = Regex("^[A-Za-z0-9_]{3,20}$")
    private val reserved = setOf("admin", "gencont")
    private val emailPattern = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    /** Correo y teléfono obligatorios, dirección opcional según instrucciones del docente. */
    fun registration(data: PlayerDraft): FormErrors {
        val common = profile(data.name, data.alias, data.avatarId)
        return common.copy(
            password = if (data.password.length < 6) "Usa al menos 6 caracteres." else null,
            email = validateEmail(data.email),
            phone = validatePhone(data.phone),
            address = validateAddress(data.address)
        )
    }

    fun editing(data: PlayerEdit): FormErrors = profile(data.name, data.alias, data.avatarId).copy(
        email = data.email?.let { validateEmail(it) },
        phone = data.phone?.let { validatePhone(it) },
        address = data.address?.let { validateAddress(it) }
    )

    fun validateEmail(raw: String): String? = when {
        raw.isBlank() -> "Ingresa tu correo electrónico."
        raw.length > 120 || !emailPattern.matches(raw.trim()) -> "Correo inválido, ejemplo: ana@correo.cl"
        else -> null
    }

    fun validatePhone(raw: String): String? {
        val value = raw.trim()
        val digits = value.count { it.isDigit() }
        return when {
            value.isBlank() -> "Ingresa tu teléfono."
            digits !in 8..15 || !value.matches(Regex("^\\+?[0-9 ()-]+$")) -> "Teléfono inválido (8 a 15 dígitos)."
            else -> null
        }
    }

    fun validateAddress(raw: String): String? =
        if (raw.trim().length > 120) "La dirección no debe superar 120 caracteres." else null

    private fun profile(name: String, alias: String, avatarId: Int): FormErrors {
        val cleanName = name.trim()
        val cleanAlias = alias.trim()
        return FormErrors(
            name = if (cleanName.length !in 2..40) "El nombre debe tener entre 2 y 40 caracteres." else null,
            alias = when {
                !validAlias.matches(cleanAlias) -> "3 a 20 caracteres: letras, números o _."
                cleanAlias.lowercase() in reserved -> "Ese alias está reservado."
                else -> null
            },
            avatar = if (avatarId !in 0..3) "Selecciona un avatar." else null
        )
    }
}
