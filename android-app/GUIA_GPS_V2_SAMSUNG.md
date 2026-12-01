# GPS v2 — Samsung Galaxy S22 / S25

Actualización puntual de la **Etapa 11**, preparada porque ambos teléfonos Samsung no obtenían ubicación con `getCurrentLocation()`.

## 1. Qué se corrigió

- En `platform/DeviceLocation.kt`, `getCurrentLocation()` se reemplazó por solicitudes **activas de actualizaciones de ubicación** mediante `FusedLocationProviderClient.requestLocationUpdates()` de Google Play services.
- Si Google no devuelve ubicación pronto, a los 12 segundos también se escuchan el proveedor de red (`NETWORK_PROVIDER`) y el de GPS (`GPS_PROVIDER`) de Android. Ambos métodos pueden competir; el primero en entregar una coordenada reciente válida gana.
- Se esperan como máximo 50 segundos, sin bloquear la interfaz. Al completar o salir del mapa se eliminan todas las escuchas para ahorrar batería.
- Los puntos demasiado antiguos (más de 2 minutos) no se usan para evitar que el mapa salte a ubicaciones obsoletas.
- Si no funciona, aparece un diagnóstico de permisos, GPS/red y Google Play; hay botones **Ajustes GPS** y **Copiar diagnóstico**.
- **No se toca Room:** continúa en la versión 8 y se conservan jugadores, cápsulas, QR y puntuaciones.

## 2. Instalar sobre la versión anterior

1. Descomprime el ZIP y abre la carpeta `AprendoIA_Etapa11` en Android Studio.
2. Si Android Studio lo solicita, copia `gradle/wrapper/gradle-wrapper.jar` desde el proyecto anterior a la misma ubicación.
3. Ejecuta `Sync Project with Gradle Files`.
4. Conecta el Samsung por USB y ejecuta la nueva versión **sobre la anterior** en el mismo teléfono, con la misma firma de desarrollo. No desinstales ni borres almacenamiento de la aplicación.
5. `versionCode` ahora es **13**. Si Android Studio todavía inicia una versión antigua, comprueba que abriste la carpeta nueva y vuelve a ejecutar **Run**.

## 3. Prueba controlada (en cada Samsung)

1. Activa Ubicación del sistema, datos móviles o Wi-Fi.
2. Abre **Ajustes > Aplicaciones > Aprendo IA Jugando en Santiago > Permisos > Ubicación**. Otorga "Permitir solo mientras se usa" y habilita **Ubicación precisa** cuando esté disponible.
3. En los ajustes de Ubicación del dispositivo, habilita *Precisión de ubicación de Google* si aparece.
4. Abre **Google Maps** y verifica si aparece el punto azul en tu ubicación real. Si no aparece, prueba al aire libre antes de diagnosticar la aplicación.
5. Sin cambiar de dispositivo, abre Aprendo IA > Mapa > **Mi ubicación** y espera hasta 50 segundos.
6. Si aparece un error, toca **Copiar diagnóstico** y comparte solo ese texto. Evita incluir tus coordenadas personales al compartir capturas.

**Interpretación del diagnóstico**:
- `Permiso: aproximado`: la aplicación tiene solamente ubicación aproximada. Puedes activar precisa para mejores distancias.
- `GPS: inactivo` y `Red: inactiva`: activa los servicios de ubicación del dispositivo.
- `Google Play: no disponible`: se intenta de todos modos el proveedor Android.
- `GPS: activo`, `Red: activa`, `Google Play: disponible`, sin coordenadas tras 50 segundos: revisar si Google Maps obtiene posición en el mismo momento; si sí, enviar Logcat de la etiqueta `AprendoIA-GPS` para analizar el fallo sin cambiar otras funciones.

## 4. Logcat opcional (si todavía falla)

Con el teléfono conectado y la app en ejecución:

- Android Studio > **Logcat**.
- Filtra por `tag:AprendoIA-GPS` o usa `adb logcat -s AprendoIA-GPS:W`.
- Pulsa **Mi ubicación**, espera el resultado y copia los errores encontrados.

Los avisos de Logcat de esta corrección no incluyen latitud ni longitud.

## 5. Prueba en emulador

El emulador **no hereda la posición física de tu computador**. En el menú `⋮ > Location` fija Santiago, Chile (latitud `-33.4489`, longitud `-70.6693`) y presiona `Set location`.

## 6. Qué se verificó y qué no

Se aprobaron las 20 comprobaciones locales existentes para la Etapa 11, las pruebas de las etapas previas y 12 controles estáticos específicos del GPS v2. Estas verificaciones **no prueban un dispositivo Android real**. La compilación Gradle y la localización en Samsung siguen pendientes de ejecución en tu Android Studio.
