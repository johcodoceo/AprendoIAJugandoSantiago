package cl.triskeledu.aprendoia.data.remote

data class RetoRemoto(
    val id: Long,
    val titulo: String,
    val descripcion: String,
    val lugar: String,
    val completado: Boolean
)

data class RetoRequest(
    val titulo: String,
    val descripcion: String,
    val lugar: String,
    val completado: Boolean
)
