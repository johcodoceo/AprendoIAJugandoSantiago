package cl.triskeledu.aprendoia.data.remote

import cl.triskeledu.aprendoia.BuildConfig
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import okhttp3.OkHttpClient

/** Clientes independientes: microservicio propio (red local) y API pública (HTTPS). */
object RedCliente {
    private val http = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    private fun cliente(base: String): Retrofit = Retrofit.Builder()
        .baseUrl(base).client(http).addConverterFactory(GsonConverterFactory.create()).build()

    val retos: RetosApi by lazy { cliente(BuildConfig.RETOS_BASE_URL).create(RetosApi::class.java) }
    val clima: ClimaApi by lazy { cliente("https://api.open-meteo.com/").create(ClimaApi::class.java) }
}
