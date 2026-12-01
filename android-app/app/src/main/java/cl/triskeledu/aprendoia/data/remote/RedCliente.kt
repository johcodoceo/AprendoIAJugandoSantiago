package cl.triskeledu.aprendoia.data.remote

import cl.triskeledu.aprendoia.BuildConfig
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import okhttp3.OkHttpClient

/** Los tres servicios propios comparten Gateway; Open-Meteo conserva su URL HTTPS. */
object RedCliente {
    private val http = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(40, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private fun cliente(base: String): Retrofit = Retrofit.Builder()
        .baseUrl(base).client(http).addConverterFactory(GsonConverterFactory.create()).build()

    private val gateway by lazy { cliente(BuildConfig.GATEWAY_BASE_URL) }

    val retos: RetosApi by lazy { gateway.create(RetosApi::class.java) }
    val selfies: SelfiesApi by lazy { gateway.create(SelfiesApi::class.java) }
    val progreso: ProgresoApi by lazy { gateway.create(ProgresoApi::class.java) }
    val clima: ClimaApi by lazy { cliente("https://api.open-meteo.com/").create(ClimaApi::class.java) }
}
