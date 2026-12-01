package cl.triskeledu.aprendoia.data.remote

import com.google.gson.annotations.SerializedName
import retrofit2.http.GET
import retrofit2.http.Query

data class ClimaResponse(val current: ClimaActual)
data class ClimaActual(
    @SerializedName("temperature_2m") val temperatura: Double,
    @SerializedName("weather_code") val codigo: Int
)

interface ClimaApi {
    @GET("v1/forecast")
    suspend fun obtenerClima(
        @Query("latitude") latitude: Double = -33.4489,
        @Query("longitude") longitude: Double = -70.6693,
        @Query("current") current: String = "temperature_2m,weather_code",
        @Query("timezone") timezone: String = "America/Santiago"
    ): ClimaResponse
}
