package cl.triskeledu.aprendoia.domain

/** Lógica pura: valida en el móvil; el backend vuelve a validar por seguridad. */
data class RetoFormErrors(
    val titulo: String? = null,
    val descripcion: String? = null,
    val lugar: String? = null
) { val valido get() = titulo == null && descripcion == null && lugar == null }

object RetoValidator {
    fun validar(titulo: String, descripcion: String, lugar: String): RetoFormErrors = RetoFormErrors(
        titulo = when {
            titulo.isBlank() -> "Ingresa un título."
            titulo.trim().length > 80 -> "Máximo 80 caracteres."
            else -> null
        },
        descripcion = when {
            descripcion.isBlank() -> "Ingresa una descripción."
            descripcion.trim().length > 240 -> "Máximo 240 caracteres."
            else -> null
        },
        lugar = when {
            lugar.isBlank() -> "Ingresa un lugar."
            lugar.trim().length > 80 -> "Máximo 80 caracteres."
            else -> null
        }
    )
}
