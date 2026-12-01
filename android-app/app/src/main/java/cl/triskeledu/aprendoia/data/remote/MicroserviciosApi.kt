package cl.triskeledu.aprendoia.data.remote

import okhttp3.MultipartBody
import okhttp3.ResponseBody
import retrofit2.http.*

data class EventoSolicitud(val pointId: Long, val code: String)
data class EventoRemoto(val pointId: Long, val kind: String, val points: Int, val evidenceId: String?, val createdAt: String)
data class ProgresoRemoto(val score: Int, val qrFound: Int, val videosSeen: Int, val selfiesCompleted: Int, val history: List<EventoRemoto>)
data class EvidenciaRemota(val id: String, val pointId: Long, val mime: String, val createdAt: String, val awarded: Boolean, val deleted: Boolean)

interface ProgresoApi {
    @POST("api/progreso/qr") suspend fun qr(@Header("Authorization") auth: String, @Body item: EventoSolicitud)
    @POST("api/progreso/video") suspend fun video(@Header("Authorization") auth: String, @Body item: EventoSolicitud)
    @GET("api/progreso") suspend fun progreso(@Header("Authorization") auth: String): ProgresoRemoto
}
interface SelfiesApi {
    @Multipart @POST("api/selfies") suspend fun subir(@Header("Authorization") auth: String, @Part("pointId") pointId: okhttp3.RequestBody, @Part photo: MultipartBody.Part): EvidenciaRemota
    @GET("api/selfies") suspend fun listar(@Header("Authorization") auth: String): List<EvidenciaRemota>
    @Streaming @GET("api/selfies/{id}/foto") suspend fun foto(@Header("Authorization") auth: String, @Path("id") id: String): ResponseBody
    @DELETE("api/selfies/{id}") suspend fun eliminar(@Header("Authorization") auth: String, @Path("id") id: String)
}
