package cl.triskeledu.aprendoia.platform

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.GoogleApiAvailability
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority

/**
 * Ubicación en primer plano, solicitada exclusivamente al pulsar "Mi ubicación".
 *
 * En algunos teléfonos, getCurrentLocation() devuelve null si aún no se ha
 * calculado una posición. Por ello escuchamos actualizaciones nuevas del
 * proveedor combinado y, en paralelo, de los proveedores de Android.
 * Se detienen siempre al encontrar posición, agotar el tiempo o salir del mapa.
 */
object DeviceLocation {
    fun hasPermission(context: Context): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

    fun requestOnce(
        context: Context,
        onStatus: (String) -> Unit = {},
        onResult: (Location?, String?) -> Unit
    ): () -> Unit {
        val session = LocationSession(context.applicationContext, onStatus, onResult)
        session.start()
        return { session.cancel() }
    }

    private class LocationSession(
        private val context: Context,
        private val onStatus: (String) -> Unit,
        private val onResult: (Location?, String?) -> Unit
    ) {
        private val handler = Handler(Looper.getMainLooper())
        private val manager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        private val hasFine = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        private var finished = false
        private var platformStarted = false
        private var fused: FusedLocationProviderClient? = null
        private var fusedCallback: LocationCallback? = null
        private val androidListeners = mutableListOf<Pair<String, LocationListener>>()
        private var fallbackTask: Runnable? = null
        private var deadlineTask: Runnable? = null
        private var googleAvailable = false
        private val errors = mutableListOf<String>()

        fun start() {
            if (!hasPermission(context)) {
                finish(null, "No hay permiso de ubicación. Permite ubicación precisa o aproximada en Ajustes de la aplicación.")
                return
            }
            if (!LocationManagerCompat.isLocationEnabled(manager)) {
                finish(null, "Ubicación desactivada en Android. Activa Ajustes > Ubicación y vuelve a intentar.")
                return
            }

            googleAvailable = try {
                GoogleApiAvailability.getInstance().isGooglePlayServicesAvailable(context) == ConnectionResult.SUCCESS
            } catch (e: Exception) {
                errors.add("Servicios de Google: ${e.javaClass.simpleName}")
                false
            }

            // Tiempo global para solicitar una posición NUEVA. Se acorta si ya hay una reciente.
            deadlineTask = Runnable {
                if (!finished) finish(null, buildDiagnostic())
            }.also { handler.postDelayed(it, 50_000L) }

            if (googleAvailable) {
                startFusedUpdates()
                // Un segundo camino se activa aunque Fused tarde, sin cancelar Fused.
                fallbackTask = Runnable { if (!finished) startAndroidProviders() }
                    .also { handler.postDelayed(it, 12_000L) }
            } else {
                onStatus("Servicios Google no disponibles; solicitando posición a Android…")
                startAndroidProviders()
            }
        }

        private fun startFusedUpdates() {
            if (finished) return
            onStatus("Buscando ubicación actual con Google (GPS, Wi-Fi y red). Puede tardar unos segundos…")
            try {
                val client = LocationServices.getFusedLocationProviderClient(context)
                fused = client
                val priority = if (hasFine) Priority.PRIORITY_HIGH_ACCURACY
                else Priority.PRIORITY_BALANCED_POWER_ACCURACY

                // Permite la primera posición válida incluso si es aproximada.
                val request = LocationRequest.Builder(priority, 2_500L)
                    .setMinUpdateIntervalMillis(1_000L)
                    .setWaitForAccurateLocation(false)
                    .build()

                val callback = object : LocationCallback() {
                    override fun onLocationResult(result: LocationResult) {
                        if (finished) return
                        result.locations.lastOrNull { isFresh(it) }?.let { finish(it, null) }
                    }
                }
                fusedCallback = callback
                client.requestLocationUpdates(request, callback, Looper.getMainLooper())
                    .addOnFailureListener { error ->
                        if (!finished) {
                            errors.add("Google: ${error.javaClass.simpleName}")
                            Log.w("AprendoIA-GPS", "No fue posible escuchar a FusedLocation", error)
                            startAndroidProviders()
                        }
                    }

                // Si otra app (Google Maps) ya obtuvo posición, se puede reutilizar
                // una coordenada RECENTE, sin esperar un GPS nuevo.
                client.lastLocation.addOnSuccessListener { cached ->
                    if (!finished && isFresh(cached)) finish(cached, null)
                }.addOnFailureListener { error ->
                    if (!finished) Log.w("AprendoIA-GPS", "Sin última ubicación de Google", error)
                }
            } catch (error: SecurityException) {
                errors.add("Permiso de Google: denegado")
                startAndroidProviders()
            } catch (error: Exception) {
                errors.add("Google: ${error.javaClass.simpleName}")
                Log.w("AprendoIA-GPS", "Error al solicitar ubicación combinada", error)
                startAndroidProviders()
            }
        }

        private fun startAndroidProviders() {
            if (finished || platformStarted) return
            platformStarted = true
            onStatus("Sin coordenadas todavía; probando directamente red móvil/Wi-Fi y GPS…")
            val providers = mutableListOf<String>()
            try {
                if (manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                    providers += LocationManager.NETWORK_PROVIDER
                }
                if (hasFine && manager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                    providers += LocationManager.GPS_PROVIDER
                }
            } catch (e: Exception) {
                errors += "Proveedores: ${e.javaClass.simpleName}"
            }

            if (providers.isEmpty()) {
                errors += "No hay proveedores Android habilitados para los permisos concedidos"
                return // Fused puede seguir trabajando hasta el límite global.
            }

            providers.forEach { provider ->
                if (finished) return@forEach
                try {
                    val listener = object : LocationListener {
                        override fun onLocationChanged(location: Location) {
                            if (!finished && isFresh(location)) finish(location, null)
                        }
                        override fun onProviderDisabled(provider: String) {
                            if (!finished) errors += "$provider se desactivó durante la búsqueda"
                        }
                    }
                    // Escucha activa, no una solicitud puntual que puede devolver null.
                    manager.requestLocationUpdates(provider, 2_000L, 0f, listener, Looper.getMainLooper())
                    androidListeners += provider to listener

                    val last = manager.getLastKnownLocation(provider)
                    if (!finished && isFresh(last)) finish(last, null)
                } catch (e: SecurityException) {
                    errors += "$provider: permiso denegado"
                } catch (e: Exception) {
                    errors += "$provider: ${e.javaClass.simpleName}"
                    Log.w("AprendoIA-GPS", "No fue posible escuchar $provider", e)
                }
            }
        }

        private fun isFresh(location: Location?): Boolean {
            if (location == null) return false
            val age = (SystemClock.elapsedRealtimeNanos() - location.elapsedRealtimeNanos) / 1_000_000L
            return age in 0L..120_000L &&
                location.latitude in -90.0..90.0 && location.longitude in -180.0..180.0
        }

        private fun buildDiagnostic(): String {
            val gps = try { manager.isProviderEnabled(LocationManager.GPS_PROVIDER) } catch (_: Exception) { false }
            val network = try { manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) } catch (_: Exception) { false }
            val permission = if (hasFine) "preciso" else "aproximado"
            val extras = if (errors.isEmpty()) "Sin error técnico informado por Android" else errors.distinct().joinToString("; ")
            return "No llegó una posición tras 50 segundos. Permiso: $permission; Google Play: ${if (googleAvailable) "disponible" else "no disponible"}; GPS: ${if (gps) "activo" else "inactivo"}; Red: ${if (network) "activa" else "inactiva"}. $extras. Comprueba en Google Maps que el punto azul aparezca y vuelve a intentarlo al aire libre."
        }

        private fun release() {
            fallbackTask?.let(handler::removeCallbacks)
            deadlineTask?.let(handler::removeCallbacks)
            fallbackTask = null
            deadlineTask = null
            fusedCallback?.let { callback ->
                try { fused?.removeLocationUpdates(callback) } catch (_: Exception) { }
            }
            fusedCallback = null
            fused = null
            androidListeners.forEach { (_, listener) ->
                try { manager.removeUpdates(listener) } catch (_: Exception) { }
            }
            androidListeners.clear()
        }

        private fun finish(location: Location?, error: String?) {
            if (finished) return
            finished = true
            release()
            onResult(location, error)
        }

        fun cancel() {
            if (finished) return
            finished = true
            release()
        }
    }
}
