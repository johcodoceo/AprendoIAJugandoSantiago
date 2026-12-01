package cl.triskeledu.aprendoia.domain

/** Lógica pura: no depende de Compose ni de Room. */
data class PlaceDraft(
    val title: String,
    val description: String,
    val latitude: String,
    val longitude: String,
    val touristSpot: Boolean
)

data class CapsuleDraft(
    val pointId: Long,
    val title: String,
    val url: String,
    val topic: String,
    val author: String
)

object CatalogRules {
    fun placeErrors(input: PlaceDraft): Map<String, String> = buildMap {
        if (input.title.trim().length !in 3..90) put("title", "Entre 3 y 90 caracteres.")
        if (input.description.trim().length !in 12..500) put("description", "Entre 12 y 500 caracteres.")
        val lat = input.latitude.trim().replace(',', '.').toDoubleOrNull()
        val lon = input.longitude.trim().replace(',', '.').toDoubleOrNull()
        // Alcance académico del mapa: área metropolitana de Santiago.
        if (lat == null || !lat.isFinite() || lat !in -34.5..-32.5)
            put("latitude", "Latitud fuera del área de Santiago (-34,5 a -32,5).")
        if (lon == null || !lon.isFinite() || lon !in -71.5..-69.0)
            put("longitude", "Longitud fuera del área de Santiago (-71,5 a -69,0).")
    }

    fun capsuleErrors(input: CapsuleDraft): Map<String, String> = buildMap {
        if (input.pointId <= 0) put("pointId", "Selecciona un lugar.")
        if (input.title.trim().length !in 5..140) put("title", "Entre 5 y 140 caracteres.")
        if (input.topic.trim().length !in 3..90) put("topic", "Entre 3 y 90 caracteres.")
        if (input.author.trim().length !in 3..90) put("author", "Entre 3 y 90 caracteres.")
        if (input.url.length > 500 || VideoSourceParser.parse(input.url.trim()) == null)
            put("url", "Usa un enlace HTTPS de YouTube o un archivo .mp4.")
    }
}
