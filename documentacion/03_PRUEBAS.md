# Guía de pruebas y evidencias
**Estado de esta entrega:** código y pruebas incluidos; no se ejecutaron suites Gradle/Maven en el entorno de generación. Revisar `pruebas/RESULTADOS_VERIFICACION.md`.

## 1. Backend (cada servicio por separado)
Con los servicios detenidos o en otras terminales, en raíz:
```powershell
foreach ($s in @('retos-service','progreso-service','selfies-service','eureka-server','api-gateway')) {
  Push-Location "backend\$s"
  try { mvn clean test; if ($LASTEXITCODE -ne 0) { throw "Fallaron las pruebas de $s" } }
  finally { Pop-Location }
}
```
Retos conserva 4 casos previos: listado, CRUD, validación, inexistentes. Progreso incorpora 2 casos de integración MockMvc: idempotencia/historial/aislamiento; rechazo de acceso, catálogo y QR previo. Selfies incorpora 3 casos: upload/consulta/aislamiento/eliminación; rechazo de bytes y QR inválidos; reintento tras 503 con ProgressClient simulado. Los nuevos tests usan H2 en memoria y secreto ficticio exclusivo de test.

## 2. Prueba real entre servicios (sin mocks)
Levantar Eureka, los tres servicios y Gateway; esperar a que las cuatro aplicaciones aparezcan UP y ejecutar desde raíz:
```powershell
powershell -ExecutionPolicy Bypass -File .\pruebas\prueba-integracion.ps1
```
Comprueba el registro Eureka, las rutas de salud a través del Gateway, CRUD de retos y bloqueo de rutas internas. Luego usa el QR de demostración del ZIP (sin rostro) para verificar la parte del servidor, crea una credencial temporal nueva, registra QR, video, carga multipart, recupera JPEG, repite la carga, verifica 110 puntos y aislamiento de una segunda credencial, rechaza archivos inválidos y elimina la evidencia. No se prueba ML Kit con este script. No usar fotos de terceros.

## 3. Android Studio / PowerShell
```powershell
cd android-app
.\gradlew.bat testDebugUnitTest
.\gradlew.bat connectedDebugAndroidTest
.\gradlew.bat assembleDebug
.\gradlew.bat informeLogicaCombinada
```
Para instrumentadas debe haber dispositivo/emulador autorizado (`adb devices`). La tarea JaCoCo requiere informes de JVM e instrumentadas. Revisar `app/build/reports/tests/testDebugUnitTest/`, `app/build/reports/androidTests/connected/`, `app/build/reports/jacoco/logicaCombinada/html/`. No afirmar que se conserva la cobertura 84% sin recalcularla.
Se agregaron pruebas Retrofit con MockWebServer (multipart, 503, 204) y dos instrumentadas Room con gateway falso (no premio sin confirmación, reintento, idempotencia, migración lógica de recompensa anterior). Las pruebas viejas de Room conservan constructor local exclusivamente de test.

## 4. Pruebas manuales en Android (capturas para evidencia)
| Caso | Pasos | Esperado |
|---|---|---|
| Inicio | Levantar 5 aplicaciones, abrir Eureka y `/api/salud/{servicio}` en 8083 | Cuatro registros UP y tres respuestas OK distintas |
| CRUD original | Crear, editar, eliminar un reto en pantalla Retos | Cambios reflejados en H2/GET |
| Clima | Actualizar temperatura | Respuesta Open-Meteo |
| QR | Escanear punto 1 con QR válido | +10 local, evento QR remoto |
| Selfie | Foto propia con rostro + QR 1, aceptar envío | +100 después de confirmación; registro remoto |
| Recuperar | Progreso > sincronizar > ver foto | Se abre JPEG descargado con autorización |
| Duplicado | Reabrir mismo lugar, reintentar API | No suma otros 100 |
| Sin red | Desconectar red antes de nueva selfie | Sin nuevo bono local; mensaje de reintento |
| Progreso caído | Detener 8082 durante carga | Error/reintento, sin premio local hasta confirmación |
| Recuperación | Si foto quedó pendiente, levantar 8082, sincronizar, recuperar | Un solo premio local/remoto |
| Eliminación | Progreso > eliminar foto remota > confirmar | No accesible; puntos históricos y foto local no se borran |
| Aislamiento | Iniciar sesión como otro jugador | No puede consultar evidencia del primero |
| Migración | Instalar sobre versión 9 con misma firma en dispositivo de prueba | Datos previos conservados; selfie antigua no suma doble al subir |
| Teléfono físico | Configurar IP LAN o adb reverse, repetir QR/selfie | Mismos resultados |

Registrar salida de terminal (mvn test), reportes Gradle, capturas de Eureka, Gateway y tres health endpoints a través del Gateway, selfie y progreso, y logs sin tokens ni rostros de terceros. Si falla un caso, guardar código HTTP, Logcat y servicio correspondiente; no generar APK final hasta corregirlo.

## Pruebas específicas Gateway
`GatewayRoutingTest` usa un backend HTTP de prueba y un registro estático para aislar el enrutamiento; verifica las tres rutas de negocio, conservación de Authorization, eliminación de X-Internal-Key, reescritura de salud y rechazo de `/internal/**`. El script PowerShell comprueba Eureka real y la carga multipart/descarga a través de Gateway. Para probar caída, detener selfies (8081), esperar que se actualice el registro/caché y comprobar que su ruta no está disponible, mientras retos sigue respondiendo. Reiniciar selfies y esperar su registro. No se ejecutaron estas pruebas en el entorno de generación.

## Scripts de cierre
`preparar-backend.ps1` ejecuta verify por aplicación y detiene la secuencia si falla Maven. `preparar-android.ps1` ejecuta pruebas JVM y compila debug; `-Instrumentadas` agrega pruebas conectadas y cobertura. `EurekaServerTest` comprueba el panel y el endpoint del registro en puerto aleatorio. Registrar resultados en `07_CHECKLIST_ENTREGA.md`. La prueba real de integración deja historial sintético en H2: ejecutar en ambiente de laboratorio separado.


## Requisito adicional: JaCoCo 80 %
Ver `documentacion/11_COBERTURA_JACOCO_80.md` desde la raíz del proyecto. En `android-app`, ejecutar `.\gradlew.bat clean` y `.\gradlew.bat :app:verificarCobertura80` con un dispositivo disponible. Se conserva el alcance de lógica de la EP4 y se exige un mínimo de instrucciones cubiertas del 80 %. Los cinco proyectos Maven generan informes separados; `preparar-backend.ps1 -Cobertura80` activa además el umbral en los tres servicios de negocio. La cobertura real de la versión nueva aún no se ha medido.
