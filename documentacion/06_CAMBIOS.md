# Registro de modificaciones
## Backend
- Se movió `backend-retos` a `backend/retos-service` conservando sus fuentes y H2 original; en 1.17 se añaden cliente Eureka y configuración de red, y se ajusta la configuración de pruebas.
- Se crearon `backend/selfies-service` y `backend/progreso-service` con Maven, Java 17, Spring Web, JDBC y H2. Separación Controller → Service → Repository. ZXing en selfies. Cada uno inicia y se prueba individualmente.
- Dos esquemas SQL separados, identificador de evidencia UUID, clave compuesta de progreso, manejo de errores y salud.

## Android
- `app/build.gradle.kts`: versionCode 21, versionName 1.16-3-microservicios, BuildConfig de tres URLs, OkHttp 4.12.0 y MockWebServer de prueba.
- `gradle.properties`, `RedCliente.kt`, `MicroserviciosApi.kt`, `PlayerRemoteAccess.kt`: configuración y APIs.
- `RemoteProgressRepository.kt`: sincronización idempotente, subida y recuperación de imágenes, eliminación.
- `SelfieRepository.kt`, `SelfieRewardDao.kt`, `SelfieRewardEntity.kt`, `AppDatabase.kt`, `Migrations.kt`: confirmación remota, migración Room 9→10.
- `AprendoIaApplication.kt`, `QrRepository.kt`, `VideoRepository.kt`: inyección de gateway real, reenvío tras eventos locales.
- `SelfieViewModel.kt`, `SelfiePhotoStore.kt`, `SelfiePhotoValidator.kt`, `SelfieTouristScreen.kt`, `ProgressScreen.kt`, `AprendoIaNavigation.kt`: flujo de selfies, recuperación y consulta remota. Se conserva CameraX, ML Kit, mapa, clima, navegación original, registro y roles.
- Tests: `MicroserviciosApiTest.kt` y ampliación de `RoomPersistenciaTest.kt`; los anteriores no se borraron.

## Archivos excluidos
Se excluyeron cachés `.gradle`, `.kotlin`, `.idea`, directorios `build`, `target`, logs temporales, `local.properties` y material de firma. Gradle Wrapper, recursos, código, documentos previos y QR se preservan. El ZIP original queda intacto. No se publicó ni se hizo commit en GitHub.

## Decisiones y pendientes
- H2 BLOB para imagen y metadatos: reduce inconsistencias entre archivo y registro. No se implementa almacenamiento de objetos externo.
- Token aleatorio por instalación/jugador, catálogo remoto administrado por configuración. No es sistema remoto de usuarios. Los QR personalizados de Admin requieren registrar su código en ambos servicios; véase instalación.
- QR y videos sincronizan con reenvío de Room; selfie requiere servidor para premio nuevo; no se suben fotos antiguas sin acción explícita. No se implementa cola persistente de WorkManager.
- Pendiente compilar, ejecutar tests nuevos y anteriores, validar UX real de CameraX/ZXing, firma de APK y cobertura. No afirmar que ya funciona en un teléfono hasta comprobarlo.

## Versión 1.17 — Eureka y Gateway
- Dos proyectos Maven adicionales: `eureka-server` (8761) y `api-gateway` (8083). Spring Cloud BOM 2024.0.1 en las cinco aplicaciones, conservando Boot 3.4.5 y Java 17. Referencia: https://spring.io/blog/2025/03/19/spring-cloud-2024-0-1-is-available/.
- Los tres servicios se registran en Eureka y escuchan solo en loopback por defecto. Gateway registra su propia instancia y enruta por nombres mediante `lb://`. Se excluye `/internal/**` del acceso público; se preserva el secreto interno.
- `ProgressClient` usa un `RestClient.Builder` con `@LoadBalanced` y descubrimiento del servicio de progreso.
- Android versionCode 22, versionName 1.17-eureka-gateway; una sola `GATEWAY_BASE_URL`, puerto 8083, `aprendoGatewayBaseUrl` opcional. No cambia Room ni las reglas de puntos en esta iteración.
- Script de inicio con cinco consolas, Eureka primero; pruebas de Gateway y script real a través de Gateway. Pruebas de negocio aisladas de Eureka. La ejecución sigue pendiente por falta de Maven/SDK en el entorno.

## Revisión de cierre 1.17
Se añadieron comprobación de requisitos, validación de puertos sin cerrar procesos, espera de registro y rutas de salud, scripts de compilación/pruebas, prueba de contexto Eureka y material de aceptación/defensa. No se modificaron las reglas de negocio ni Room en esta revisión. Se aplaza la ejecución de pruebas a solicitud del usuario.


## Requisito adicional: JaCoCo 80 %
Ver `documentacion/11_COBERTURA_JACOCO_80.md` desde la raíz del proyecto. En `android-app`, ejecutar `.\gradlew.bat clean` y `.\gradlew.bat :app:verificarCobertura80` con un dispositivo disponible. Se conserva el alcance de lógica de la EP4 y se exige un mínimo de instrucciones cubiertas del 80 %. Los cinco proyectos Maven generan informes separados; `preparar-backend.ps1 -Cobertura80` activa además el umbral en los tres servicios de negocio. La cobertura real de la versión nueva aún no se ha medido.
