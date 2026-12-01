# Manual Android Studio
## Emulador
1. Abrir la carpeta `android-app` (contiene `settings.gradle.kts` y `gradlew.bat`), no únicamente `app`.
2. Configurar JDK 17 en Gradle, instalar SDK 35 y aceptar dependencias. Sincronizar Gradle.
3. Confirmar `aprendoApiHost=10.0.2.2` en `gradle.properties`.
4. Encender backend y seleccionar un emulador con API 26 o superior. Ejecutar Run (debug).
5. Registrar o iniciar sesión como jugador. Probar Retos en línea y clima, descubrir un QR de `QR_PRUEBA`, tomar selfie con rostro y QR de un punto turístico. Ver la bonificación de 100 puntos tras respuesta del servidor. Ir a Mi puntaje y progreso > Sincronizar y consultar servidor > Ver foto del servidor.

URL única de Android para los tres servicios: `http://10.0.2.2:8083/`. El Gateway conserva las rutas REST originales.

## Celular físico
1. Conectar teléfono y computador a la misma red privada.
2. Ejecutar `ipconfig` para obtener la IPv4 de la interfaz WiFi/Ethernet activa.
3. Cambiar `aprendoApiHost=IP_REAL_DEL_PC` en `gradle.properties`, sincronizar Gradle y reinstalar. No usar localhost desde el teléfono.
4. Permitir solo el puerto TCP 8083 en el firewall del PC para red privada/laboratorio. Comprobar desde el teléfono `http://IP_REAL_DEL_PC:8083/api/salud` y `/api/salud/selfies`.
5. Alternativa USB: `adb reverse tcp:8083 tcp:8083`, configurar `aprendoApiHost=127.0.0.1`, sincronizar y reinstalar.

El override opcional es `aprendoGatewayBaseUrl` (debe terminar en `/`). Los tres overrides antiguos ya no se utilizan. El host se compila en BuildConfig. Open-Meteo usa HTTPS independiente. No es necesario que el teléfono acceda a Eureka ni a los tres puertos internos.

## Migración de Room y selfies anteriores
- La base SQLite pasa de versión 9 a 10 con `MIGRATION_9_10`; solo se agrega `remoteId` nullable a `selfie_rewards`. Se preservan todas las migraciones existentes, datos locales y puntajes.
- Para actualizar sin perder datos, instalar con mismo applicationId y misma clave de firma (la original no viene en el ZIP). Si cambia la firma Android exigirá desinstalar; eso borra Room y credenciales locales. No desinstalar sin respaldo. Pruebe primero en un emulador separado.
- Las selfies antiguas se mantienen en la galería y no se suben automáticamente. Abrir su lugar > Ver selfie guardada > Sincronizar foto anterior. ML Kit valida otra vez, se registra evidencia en servidor y se vincula `remoteId` sin sumar 100 puntos adicionales a Room. Si la imagen ya no está disponible, no se puede migrar automáticamente.
- En fallos de red no se suman nuevos 100 puntos. La captura temporal puede descartarse; reintentar con foto original de galería o nueva captura. Si ya existe una evidencia en servidor sin confirmar localmente, en Progreso pulsar Recuperar / sincronizar premio; se descarga y revalida con ML Kit, se reenvía de forma idempotente y se vincula Room. El backend conserva la primera evidencia válida del par jugador/lugar; para evitar diferencias de foto local y remota usar esa recuperación o la misma foto, no una captura diferente.
- Los QR y videos funcionan offline y se reenvían tras acciones exitosas y al pulsar Sincronizar. La pantalla distingue puntaje local y remoto. Si el catálogo cambió, los eventos rechazados permanecen locales; actualizar catálogo en servidor y reintentar. No se sobrescribe el puntaje local desde el total remoto.
- Eliminar evidencia remota deja el histórico de recompensa y la copia local. Para borrar también la copia local, hacerlo desde Galería. Una evidencia eliminada no puede recrear el mismo premio.
