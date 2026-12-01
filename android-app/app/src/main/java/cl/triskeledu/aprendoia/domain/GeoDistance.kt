package cl.triskeledu.aprendoia.domain

import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/** Distancia aproximada entre dos coordenadas, en metros (Haversine). */
object GeoDistance {
    fun meters(fromLat: Double, fromLng: Double, toLat: Double, toLng: Double): Double {
        require(fromLat in -90.0..90.0 && toLat in -90.0..90.0)
        require(fromLng in -180.0..180.0 && toLng in -180.0..180.0)
        val lat1 = Math.toRadians(fromLat)
        val lat2 = Math.toRadians(toLat)
        val deltaLat = Math.toRadians(toLat - fromLat)
        val deltaLon = Math.toRadians(toLng - fromLng)
        val a = sin(deltaLat / 2).pow(2) + cos(lat1) * cos(lat2) * sin(deltaLon / 2).pow(2)
        return 2 * 6_371_000.0 * asin(sqrt(min(1.0, a)))
    }

    fun label(meters: Double): String =
        if (meters < 1000) "${meters.toInt()} m aprox." else "%.1f km aprox.".format(java.util.Locale.forLanguageTag("es-CL"), meters / 1000)
}
