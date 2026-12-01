package cl.triskeledu.aprendoia.data.remote

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface RetosApi {
    @GET("api/retos")
    suspend fun listar(): List<RetoRemoto>

    @POST("api/retos")
    suspend fun crear(@Body request: RetoRequest): RetoRemoto

    @PUT("api/retos/{id}")
    suspend fun actualizar(@Path("id") id: Long, @Body request: RetoRequest): RetoRemoto

    @DELETE("api/retos/{id}")
    suspend fun eliminar(@Path("id") id: Long)
}
