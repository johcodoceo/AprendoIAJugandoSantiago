> **GUÍA ANTERIOR (GPS v1).** Para esta versión utiliza `GUIA_GPS_V2_SAMSUNG.md` como referencia principal.

# Corrección GPS para la Etapa 11 — “Mi ubicación”

Este paquete parte **íntegramente de la Etapa 11** y modifica exclusivamente el proveedor de ubicación, su llamada desde el mapa, la dependencia Gradle y la numeración de versión. **No cambia Room (versión 8)**, las cuentas, los QR, los videos ni los puntajes.

## ¿Por qué fallaba?

El archivo `platform/DeviceLocation.kt` anterior seleccionaba el proveedor GPS tan pronto como este estuviera activado. Al recibir `null` finalizaba la solicitud sin intentar el proveedor de red. En interiores puede no haber fijación satelital inmediata. El emulador, por su parte, devuelve la posición GPS simulada configurada en sus controles, que puede corresponder a EE. UU. u otro país.

## ¿Qué cambia?

- Primero intenta una **posición reciente** con `FusedLocationProviderClient` de Google Play services, combinando GPS, Wi-Fi y red celular.
- Si no hay Play services, la consulta falla o no entrega ubicación, prueba el proveedor de **red** y luego **GPS**, cada uno con un límite de espera.
- Descarta ubicaciones demasiado antiguas; respeta permiso de ubicación **aproximada** o **precisa** según lo concedido.
- Distingue en pantalla las fases de búsqueda y los errores más habituales (ubicación apagada, falta de señal, permisos).
- La solicitud puede cancelarse al abandonar el mapa para evitar resultados tardíos.
- Conserva el control **Volver a Santiago**: no debe confundirse con **Mi ubicación**, que apunta a la posición REAL o simulada del dispositivo.

## Instalar sin perder datos

1. Descomprime el nuevo ZIP.
2. Copia `gradle/wrapper/gradle-wrapper.jar` desde la versión instalada que ya compila.
3. Abre `AprendoIA_Etapa11` con **File → Open** en Android Studio y sincroniza Gradle. Se descargará la dependencia `com.google.android.gms:play-services-location:21.3.0` si no está en caché.
4. Instala la aplicación sobre la misma versión, en el mismo dispositivo, con la misma firma debug. **No desinstales ni borres datos**. `applicationId` permanece igual y `versionCode` pasa de 11 a 12.
5. Permite ubicación precisa cuando Android la solicite si quieres mejores distancias; la ubicación aproximada también está soportada.

## Prueba en teléfono físico

1. Activa **Ubicación** del teléfono. En **Ajustes > Aplicaciones > Aprendo IA > Permisos > Ubicación**, permite uso durante la aplicación y selecciona **Ubicación precisa** si está disponible.
2. Activa datos móviles o Wi-Fi. En dispositivos con Google Play services, activa la mejora de precisión de ubicación, si existe en Ajustes de ubicación.
3. Abre **Google Maps** (u otra aplicación de mapas) y comprueba si consigue localizarte. Haz la prueba al aire libre si estás dentro de un edificio.
4. Abre Aprendo IA > Mapa > **Mi ubicación** y espera hasta aproximadamente 45 segundos en condiciones difíciles. Debe mostrar coordenadas, precisión aproximada y mover la vista del mapa.
5. Si Google Maps tampoco logra ubicarte, el problema puede provenir de permisos o del servicio de ubicación del teléfono, no del mapa de Aprendo IA.

## Prueba en emulador Android Studio

1. Abre el emulador > `⋮` (**Extended Controls**) > **Location** > **Single points**.
2. Busca **Santiago, Chile** y pulsa **Set location** o configura las coordenadas latitud `-33.4489`, longitud `-70.6693` (revisa el orden de los campos).
3. Vuelve al mapa, toca **Mi ubicación** y comprueba que se centre donde configuraste.
4. Cuando utilices el emulador, **Mi ubicación no indica dónde está tu PC**: representa la ubicación simulada del AVD.

## Verificaciones pendientes

El código se revisó estáticamente y las pruebas locales no Android del proyecto pasan. La compilación con Android SDK, la disponibilidad de Google Play services, los tiempos reales del GPS y el comportamiento en tu teléfono deben verificarse en Android Studio. No se solicita ningún permiso de ubicación en segundo plano.
