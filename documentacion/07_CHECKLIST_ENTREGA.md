# Checklist de aceptación y evidencias

Versión candidata 1.17-eureka-gateway. Fecha de ejecución: __________. Equipo/JDK: __________. Dispositivo/API: __________. Evaluador: __________.

Todos los resultados de ejecución están **pendientes**. Completar después de ejecutar; no usar los resultados históricos de la EP4 para acreditar esta versión. Registrar resultado real (OK / fallo / no ejecutada) y evidencia en cada fila.

| ID | Caso | Resultado esperado | Resultado real / evidencia |
|---|---|---|---|
| B01 | Maven verify Eureka | Arranca contexto; panel y registro HTTP disponibles | Pendiente |
| B02 | Maven verify retos | Listado, CRUD, validación y 404 | Pendiente |
| B03 | Maven verify progreso | Puntos e idempotencia, aislamiento y QR previo | Pendiente |
| B04 | Maven verify selfies | Carga, descarga, privacidad, inválidos y reintento | Pendiente |
| B05 | Maven verify Gateway | Enrutamiento, autorización, salud, rutas internas bloqueadas | Pendiente |
| I01 | Arranque de cinco aplicaciones | Cuatro clientes UP en Eureka; Gateway responde | Pendiente |
| I02 | CRUD por Gateway | Crear, leer, actualizar y borrar reto | Pendiente |
| I03 | QR y video sintéticos | 10 puntos por QR; video registrado sin sumar puntos | Pendiente |
| I04 | Multipart por Gateway | Evidencia UUID y confirmación de 100 puntos | Pendiente |
| I05 | Reintento mismo jugador/lugar | Misma evidencia, 110 puntos totales del caso | Pendiente |
| I06 | Descarga con credencial correcta | JPEG recuperado | Pendiente |
| I07 | Otra credencial / anónimo | 404 / 401 | Pendiente |
| I08 | Archivo inválido | 415 | Pendiente |
| I09 | Eliminar foto | Foto inaccesible; recompensa histórica permanece | Pendiente |
| I10 | Ruta interna desde Gateway | 404; no se puede otorgar premio directo | Pendiente |
| A01 | Gradle assembleDebug | APK debug generado | Pendiente |
| A02 | testDebugUnitTest | Suite JVM registrada | Pendiente |
| A03 | connectedDebugAndroidTest | Suite instrumentada registrada | Pendiente |
| A04 | informeLogicaCombinada | Cobertura real de esta versión | Pendiente |
| A05 | Login, registro y roles locales | Conservan funcionamiento | Pendiente |
| A06 | Mapa, GPS, QR, videos y clima | Conservan funcionamiento | Pendiente |
| A07 | Foto propia con cara y QR válido | Validación ML Kit y confirmación backend | Pendiente |
| A08 | Foto sin rostro o QR incorrecto | Rechazo antes de subir desde Android | Pendiente |
| A09 | Sin red durante selfie nueva | No se suma el bono; permite reintentar | Pendiente |
| A10 | Progreso caído y recuperado | Reintento sin duplicar recompensa | Pendiente |
| A11 | Recuperación en pantalla Progreso | Se abre foto remota autorizada | Pendiente |
| A12 | Migración Room 9 a 10 | Puntajes y datos previos conservados (misma firma) | Pendiente |
| A13 | Teléfono físico en LAN o USB | Todas las llamadas propias por Gateway | Pendiente |
| A14 | APK release firmado | Instala y ejecuta en dispositivo de prueba | Pendiente |

## Capturas recomendadas
- E01: terminal Maven con BUILD SUCCESS y resumen real de pruebas por servicio.
- E02: panel Eureka con cuatro aplicaciones UP.
- E03: salud Gateway y listado de retos en 8083.
- E04: CRUD desde Android, consulta GET en Gateway.
- E05: pantalla de escaneo y selfie con consentimiento; evita mostrar rostros en entregas públicas.
- E06: progreso antes y después del premio; reintento sin duplicación.
- E07: consulta remota y recuperación de foto con propietario autorizado.
- E08: error de acceso y rechazo de archivo inválido (sin mostrar credenciales).
- E09: reportes reales JVM, instrumentadas y JaCoCo.
- E10: APK instalado en emulador y teléfono físico.

## Criterio de cierre
No presentar como validada una versión con compilación fallida o casos críticos pendientes. Conservar los reportes originales de las pruebas y registrar los defectos. El análisis estático no sustituye ejecución de Maven, Gradle y el dispositivo.


## Requisito adicional: JaCoCo 80 %
Ver `documentacion/11_COBERTURA_JACOCO_80.md` desde la raíz del proyecto. En `android-app`, ejecutar `.\gradlew.bat clean` y `.\gradlew.bat :app:verificarCobertura80` con un dispositivo disponible. Se conserva el alcance de lógica de la EP4 y se exige un mínimo de instrucciones cubiertas del 80 %. Los cinco proyectos Maven generan informes separados; `preparar-backend.ps1 -Cobertura80` activa además el umbral en los tres servicios de negocio. La cobertura real de la versión nueva aún no se ha medido.
